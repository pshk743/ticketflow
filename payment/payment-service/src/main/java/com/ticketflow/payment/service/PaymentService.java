package com.ticketflow.payment.service;

import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.api.dto.response.ProcessPaymentResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.payment.client.ProcessorServiceClient;
import com.ticketflow.payment.client.TicketServiceClient;
import com.ticketflow.payment.client.UserServiceClient;
import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.dto.response.TransactionResponse;
import com.ticketflow.payment.mapper.TransactionResponseMapper;
import com.ticketflow.payment.mapper.PaymentResponseMapper;
import com.ticketflow.payment.mapper.ProcessorRequestMapper;
import com.ticketflow.payment.exception.DownstreamServiceException;
import com.ticketflow.payment.exception.InvalidPaymentDataException;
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
        try {
            userServiceClient.getUserById(request.userId());

            TicketResponse ticket = ticketServiceClient.getTicket(request.ticketId());
            
            if (!"RESERVED".equals(ticket.status())) {
                log.warn("Payment failed: ticket not reserved - ticketId={}, status={}", request.ticketId(), ticket.status());
                throw new IllegalStateException("Ticket must be reserved first. Current status: " + ticket.status());
            }

            if (ticket.userId() == null || !ticket.userId().equals(request.userId())) {
                log.warn("Payment failed: ticket reserved by another user - ticketId={}, ticketUserId={}, requestUserId={}",
                        request.ticketId(), ticket.userId(), request.userId());
                throw new SecurityException("Ticket is reserved by another user");
            }

            if (ticket.price().compareTo(request.amount()) != 0) {
                log.warn("Payment failed: amount mismatch - expected={}, received={}, ticketId={}", ticket.price(), request.amount(), request.ticketId());
                throw new IllegalArgumentException("Amount mismatch. Expected: " + ticket.price() + ", received: " + request.amount());
            }

            ProcessPaymentRequest processorRequest = processorRequestMapper.toProcessPaymentRequest(request);
            ProcessPaymentResponse response = processorServiceClient.process(processorRequest);

            if (response.success()) {
                ticketServiceClient.payForTicket(request.ticketId());
            }

            TransactionEntity transaction = toSuccessTransaction(request, response);
            transactionRepository.save(transaction);
            log.info("Payment processed: ticketId={}, userId={}, txId={}", request.ticketId(), request.userId(), response.transactionId());
            
            return paymentResponseMapper.toPaymentResponse(transaction);
            
        } catch (DownstreamServiceException e) {
            log.warn("Downstream service unavailable: {}", e.getServiceName());
            throw e;
        } catch (InvalidPaymentDataException e) {
            throw e;
        } catch (SecurityException e) {
            throw e;
        } catch (Exception e) {
            log.error("Payment processing error: userId={}, ticketId={}, reason={}", request.userId(), request.ticketId(), e.getMessage());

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
