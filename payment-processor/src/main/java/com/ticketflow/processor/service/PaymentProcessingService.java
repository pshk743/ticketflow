package com.ticketflow.processor.service;

import com.ticketflow.processor.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.dto.response.ProcessPaymentResponse;
import com.ticketflow.processor.mapper.PaymentMapper;
import com.ticketflow.processor.model.PaymentResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentProcessingService {

    private final MockPaymentGateway mockPaymentGateway;
    private final PaymentMapper paymentMapper;

    public ProcessPaymentResponse processPayment(ProcessPaymentRequest request) {
        log.info("Processing payment for ticket {} - amount: {}", 
            request.ticketId(), request.amount());

        PaymentResult result = mockPaymentGateway.processPayment();

        return paymentMapper.toResponse(result);
    }
}
