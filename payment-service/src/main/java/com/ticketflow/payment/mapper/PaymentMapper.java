package com.ticketflow.payment.mapper;

import com.ticketflow.payment.dto.response.ProcessorPaymentResponse;
import com.ticketflow.payment.dto.response.PaymentResponse;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public PaymentResponse toResponse(ProcessorPaymentResponse processorResponse) {
        return new PaymentResponse(
            processorResponse.success(),
            processorResponse.transactionId()
        );
    }
}
