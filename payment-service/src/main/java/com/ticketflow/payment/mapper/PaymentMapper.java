package com.ticketflow.payment.mapper;

import com.ticketflow.payment.dto.response.TransactionResponse;
import com.ticketflow.payment.model.Transaction;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public TransactionResponse toTransactionResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getTicketId(),
                transaction.getAmount(),
                transaction.getPaymentMethod(),
                transaction.isSuccess(),
                transaction.getTransactionId(),
                transaction.getCreatedAt()
        );
    }
}
