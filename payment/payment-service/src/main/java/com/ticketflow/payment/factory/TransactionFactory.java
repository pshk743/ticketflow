package com.ticketflow.payment.factory;

import com.ticketflow.payment.dto.request.PaymentProcessRequest;
import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.enums.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TransactionFactory {

    public TransactionEntity createPending(Long userId, PaymentProcessRequest request) {
        String idempotencyKey = UUID.randomUUID().toString();

        TransactionEntity transaction = new TransactionEntity();
        transaction.setUserId(userId);
        transaction.setTicketId(request.ticketId());
        transaction.setAmount(request.amount());
        transaction.setPaymentMethod(request.paymentMethod());
        transaction.setStatus(PaymentStatus.PENDING);
        transaction.setSuccess(false);
        transaction.setActiveTicketId(request.ticketId());
        transaction.setIdempotencyKey(idempotencyKey);
        transaction.setTransactionId("PENDING-" + idempotencyKey);
        return transaction;
    }
}
