package com.ticketflow.payment.statemachine;

import com.ticketflow.payment.entity.TransactionEntity;
import com.ticketflow.payment.enums.PaymentEvent;
import com.ticketflow.payment.enums.PaymentStatus;
import com.ticketflow.payment.exception.InvalidPaymentStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentStateMachine {

    private static final Map<PaymentStatus, Map<PaymentEvent, PaymentStatus>> TRANSITIONS = Map.of(
            PaymentStatus.PENDING, Map.of(
                    PaymentEvent.COMPLETE, PaymentStatus.SUCCESS,
                    PaymentEvent.FAIL, PaymentStatus.FAILED
            ),
            PaymentStatus.SUCCESS, Map.of(),
            PaymentStatus.FAILED, Map.of()
    );

    public void apply(TransactionEntity transaction, PaymentEvent event) {
        PaymentStatus current = transaction.getStatus();
        PaymentStatus next = TRANSITIONS
                .getOrDefault(current, Map.of())
                .get(event);

        if (next == null) {
            throw new InvalidPaymentStateTransitionException(current, event);
        }

        transaction.setStatus(next);
        applySideEffects(transaction, event);
    }

    private void applySideEffects(TransactionEntity transaction, PaymentEvent event) {
        switch (event) {
            case COMPLETE:
                transaction.setSuccess(true);
                transaction.setActiveTicketId(transaction.getTicketId());
                break;
            case FAIL:
                transaction.setSuccess(false);
                transaction.setActiveTicketId(null);
                break;
            default:
                break;
        }
    }
}
