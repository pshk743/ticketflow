package com.ticketflow.processor.mapper;

import com.ticketflow.processor.dto.response.ProcessPaymentResponse;
import com.ticketflow.processor.model.PaymentResult;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public ProcessPaymentResponse toResponse(PaymentResult result) {
        return new ProcessPaymentResponse(
            result.success(),
            result.transactionId()
        );
    }
}
