package com.ticketflow.payment.service;

import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.user.dto.response.UserResponse;
import com.ticketflow.payment.client.ProcessorServiceClient;
import com.ticketflow.payment.client.TicketServiceClient;
import com.ticketflow.payment.client.UserServiceClient;
import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.dto.response.TransactionResponse;
import com.ticketflow.payment.mapper.TransactionResponseMapper;
import com.ticketflow.payment.mapper.PaymentResponseMapper;
import com.ticketflow.payment.mapper.ProcessorRequestMapper;
import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final ProcessorServiceClient processorServiceClient;
    private final TicketServiceClient ticketServiceClient;
    private final UserServiceClient userServiceClient;
    private final TransactionResponseMapper transactionResponseMapper;
    private final PaymentResponseMapper paymentResponseMapper;
    private final ProcessorRequestMapper processorRequestMapper;
    private final TransactionRepository transactionRepository;

    @Transactional
    public PaymentResponse processPayment(PaymentProcessRequest request) {
        log.info("Payment Service: Processing payment for user {} - ticket {} - amount: {} {}", 
            request.userId(), request.ticketId(), request.amount(), request.paymentMethod());

        try {
            log.info("Validating user {} through User Service...", request.userId());
            UserResponse user = userServiceClient.getUserById(request.userId());
            if (user == null) {
                throw new IllegalStateException("User not found: " + request.userId());
            }
            log.info("User validation successful: {}", user.username());

            log.info("Checking ticket {} through Ticket Service...", request.ticketId());
            TicketResponse ticket = ticketServiceClient.getTicket(request.ticketId());
            
            if (!"RESERVED".equals(ticket.status())) {
                throw new IllegalStateException("Ticket must be reserved first. Current status: " + ticket.status());
            }

            if (ticket.price().compareTo(request.amount()) != 0) {
                throw new IllegalArgumentException("Amount mismatch. Expected: " + ticket.price() + ", received: " + request.amount());
            }
            
            log.info("Ticket validation successful. Price: {}, Status: {}", ticket.price(), ticket.status());

            ProcessPaymentRequest processorRequest = processorRequestMapper.toProcessorRequest(request);
            
            log.info("Sending request to Payment Processor...");
            ProcessPaymentResponse response = processorServiceClient.processPayment(processorRequest);

            log.info("Payment response - success: {}, txId: {}", response.success(), response.transactionId());

            if (response.success()) {
                log.info("Payment successful, updating ticket status to PAID...");
                ticketServiceClient.payForTicket(request.ticketId());
                log.info("Ticket {} status updated to PAID", request.ticketId());
            }

            TransactionEntity transaction = toSuccessTransaction(request, response);
            transactionRepository.save(transaction);
            log.info("Transaction saved to database: {}", transaction.getId());
            
            return paymentResponseMapper.toPaymentResponse(transaction);
            
        } catch (Exception e) {
            log.error("ERROR processing payment: {}", e.getMessage(), e);

            TransactionEntity failedTransaction = toFailedTransaction(request);
            transactionRepository.save(failedTransaction);
            
            return paymentResponseMapper.toPaymentResponse(failedTransaction);
        }
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAllOrderByCreatedAtDesc().stream()
            .map(transactionResponseMapper::toTransactionResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {
        log.info("Fetching payment with id: {}", id);
        TransactionEntity transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
        return paymentResponseMapper.toPaymentResponse(transaction);
    }

    private TransactionEntity toSuccessTransaction(PaymentProcessRequest request, ProcessPaymentResponse response) {
        return TransactionEntity.builder()
            .userId(request.userId())
            .ticketId(request.ticketId())
            .amount(request.amount())
            .paymentMethod(request.paymentMethod())
            .success(response.success())
            .transactionId(response.transactionId())
            .build();
    }

    private TransactionEntity toFailedTransaction(PaymentProcessRequest request) {
        return TransactionEntity.builder()
            .userId(request.userId())
            .ticketId(request.ticketId())
            .amount(request.amount())
            .paymentMethod(request.paymentMethod())
            .success(false)
            .transactionId("FAILED-" + System.currentTimeMillis())
            .build();
    }
}
