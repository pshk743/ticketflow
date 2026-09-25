package com.ticketflow.payment.service;

import com.ticketflow.payment.client.ProcessorClient;
import com.ticketflow.payment.dto.request.ProcessorPaymentRequest;
import com.ticketflow.payment.dto.response.ProcessorPaymentResponse;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.dto.response.TransactionResponse;
import com.ticketflow.payment.mapper.PaymentMapper;
import com.ticketflow.payment.model.Transaction;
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
    private final PaymentMapper paymentMapper;
    private final TransactionRepository transactionRepository;

    @Transactional
    public PaymentResponse processPayment(Long ticketId, BigDecimal amount, String method) {
        log.info("Payment Service: Processing payment for ticket {} - amount: {} {}", ticketId, amount, method);

        try {
            ProcessorPaymentRequest request = 
                new ProcessorPaymentRequest(ticketId, amount, method);
            
            log.info("Sending request to Payment Processor...");

            ProcessorPaymentResponse response = processorClient.processPayment(request);

            log.info("Payment response - success: {}, txId: {}", response.success(), response.transactionId());

            Transaction transaction = toSuccessTransaction(ticketId, amount, method, response);
            transactionRepository.save(transaction);
            log.info("Transaction saved to database: {}", transaction.getId());
            
            return new PaymentResponse(response.success(), response.transactionId());
            
        } catch (Exception e) {
            log.error("ERROR calling Payment Processor: {}", e.getMessage(), e);

            Transaction failedTransaction = toFailedTransaction(ticketId, amount, method);
            transactionRepository.save(failedTransaction);
            
            return new PaymentResponse(false, null);
        }
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAllOrderByCreatedAtDesc().stream()
            .map(paymentMapper::toTransactionResponse)
            .toList();
    }

    private Transaction toSuccessTransaction(Long ticketId, BigDecimal amount, String method, ProcessorPaymentResponse response) {
        return Transaction.builder()
            .ticketId(ticketId)
            .amount(amount)
            .paymentMethod(method)
            .success(response.success())
            .transactionId(response.transactionId())
            .build();
    }

    private Transaction toFailedTransaction(Long ticketId, BigDecimal amount, String method) {
        return Transaction.builder()
            .ticketId(ticketId)
            .amount(amount)
            .paymentMethod(method)
            .success(false)
            .transactionId("FAILED-" + System.currentTimeMillis())
            .build();
    }
}
