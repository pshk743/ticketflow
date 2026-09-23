package com.ticketflow.payment.service;

import com.ticketflow.payment.client.ProcessorClient;
import com.ticketflow.payment.dto.request.ProcessorPaymentRequest;
import com.ticketflow.payment.dto.response.ProcessorPaymentResponse;
import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.mapper.PaymentMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final ProcessorClient processorClient;
    private final PaymentMapper paymentMapper;

    public PaymentResponse processPayment(Long ticketId, BigDecimal amount, String method) {
        log.info("Payment Service: Processing payment for ticket {} - amount: {} {}", ticketId, amount, method);

        try {
            ProcessorPaymentRequest request = 
                new ProcessorPaymentRequest(ticketId, amount, method);
            
            log.info("Sending request to Payment Processor...");

            ProcessorPaymentResponse response = processorClient.processPayment(request);

            log.info("Payment response - success: {}, txId: {}", response.success(), response.transactionId());
            return paymentMapper.toResponse(response);
            
        } catch (Exception e) {
            log.error("ERROR calling Payment Processor: {}", e.getMessage(), e);
            return new PaymentResponse(false, null);
        }
    }
}
