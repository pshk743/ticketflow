package com.ticketflow.processor.factory;

import com.ticketflow.processor.api.dto.request.ProcessPaymentRequest;
import com.ticketflow.processor.entity.ChargeEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ChargeFactory {

    public ChargeEntity createCharge(ProcessPaymentRequest request, boolean success) {
        ChargeEntity charge = new ChargeEntity();
        charge.setIdempotencyKey(request.idempotencyKey());
        charge.setTicketId(request.ticketId());
        charge.setAmount(request.amount());
        charge.setMethod(request.method());
        charge.setSuccess(success);
        charge.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8));
        return charge;
    }
}
