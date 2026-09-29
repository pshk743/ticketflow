package com.ticketflow.payment.service;

import com.ticketflow.processor.api.client.ProcessorClient;
import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import com.ticketflow.ticket.api.client.TicketClient;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.dto.response.TransactionResponse;
import com.ticketflow.payment.mapper.TransactionResponseMapper;
import com.ticketflow.payment.mapper.PaymentResponseMapper;
import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final ProcessorClient processorClient;
    private final TicketClient ticketClient;
    private final TransactionResponseMapper transactionResponseMapper;
    private final PaymentResponseMapper paymentResponseMapper;
    private final TransactionRepository transactionRepository;

    @Transactional
    public PaymentResponse processPayment(Long ticketId, BigDecimal amount, String method) {
        log.info("Payment Service: Processing payment for ticket {} - amount: {} {}", ticketId, amount, method);

        try {
            log.info("Checking ticket {} through Ticket Service...", ticketId);
            TicketResponse ticket = ticketClient.getTicket(ticketId);
            
            if (!"RESERVED".equals(ticket.status())) {
                throw new IllegalStateException("Ticket must be reserved first. Current status: " + ticket.status());
            }

            if (ticket.price().compareTo(amount) != 0) {
                throw new IllegalArgumentException("Amount mismatch. Expected: " + ticket.price() + ", received: " + amount);
            }
            
            log.info("Ticket validation successful. Price: {}, Status: {}", ticket.price(), ticket.status());

            ProcessPaymentRequest processorRequest = new ProcessPaymentRequest(ticketId, amount, method);
            
            log.info("Sending request to Payment Processor...");
            ProcessPaymentResponse response = processorClient.processPayment(processorRequest);

            log.info("Payment response - success: {}, txId: {}", response.success(), response.transactionId());

            if (response.success()) {
                log.info("Payment successful, updating ticket status to PAID...");
                ticketClient.payForTicket(ticketId);
                log.info("Ticket {} status updated to PAID", ticketId);
            }

            TransactionEntity transaction = toSuccessTransaction(ticketId, amount, method, response);
            transactionRepository.save(transaction);
            log.info("Transaction saved to database: {}", transaction.getId());
            
            return paymentResponseMapper.toPaymentResponse(transaction);
            
        } catch (Exception e) {
            log.error("ERROR processing payment: {}", e.getMessage(), e);

            TransactionEntity failedTransaction = toFailedTransaction(ticketId, amount, method);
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

    private TransactionEntity toSuccessTransaction(Long ticketId, BigDecimal amount, String method, ProcessPaymentResponse response) {
        return TransactionEntity.builder()
            .ticketId(ticketId)
            .amount(amount)
            .paymentMethod(method)
            .success(response.success())
            .transactionId(response.transactionId())
            .build();
    }

    private TransactionEntity toFailedTransaction(Long ticketId, BigDecimal amount, String method) {
        return TransactionEntity.builder()
            .ticketId(ticketId)
            .amount(amount)
            .paymentMethod(method)
            .success(false)
            .transactionId("FAILED-" + System.currentTimeMillis())
            .build();
    }
}
