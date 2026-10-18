package com.ticketflow.payment.exception;

import com.ticketflow.payment.enums.PaymentEvent;
import com.ticketflow.payment.enums.PaymentStatus;

public class InvalidPaymentStateTransitionException extends RuntimeException {

    public InvalidPaymentStateTransitionException(PaymentStatus from, PaymentEvent event) {
        super("Cannot apply event " + event + " in state " + from);
    }
}
