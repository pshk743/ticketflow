package com.ticketflow.payment.mapper;

import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import org.springframework.stereotype.Component;

@Component
public class ProcessorRequestMapper {

    public ProcessPaymentRequest toProcessPaymentRequest(PaymentProcessRequest request, String idempotencyKey) {
        return new ProcessPaymentRequest(
            request.ticketId(),
            request.amount(),
            request.paymentMethod(),
            idempotencyKey
        );
    }
}
