package com.ticketflow.payment.mapper;

import com.ticketflow.payment.dto.response.TransactionResponse;
import com.ticketflow.payment.entity.TransactionEntity;
import org.springframework.stereotype.Component;

@Component
public class TransactionResponseMapper {

    public TransactionResponse toTransactionResponse(TransactionEntity transaction) {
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
