package com.ticketflow.payment.mapper;

import com.ticketflow.payment.dto.response.PaymentResponse;
import com.ticketflow.payment.entity.TransactionEntity;
import org.springframework.stereotype.Component;

@Component
public class PaymentResponseMapper {

    public PaymentResponse toPaymentResponse(TransactionEntity transaction) {
        return new PaymentResponse(
                transaction.getId(),
                transaction.getTicketId(),
                transaction.isSuccess() ? "SUCCESS" : "FAILED",
                transaction.getTransactionId()
        );
    }
}
