package com.ticketflow.ticket.exception;

import com.ticketflow.ticket.enums.TicketEvent;
import com.ticketflow.ticket.enums.TicketState;

public class InvalidStateTransitionException extends RuntimeException {

    public InvalidStateTransitionException(TicketState from, TicketEvent event) {
        super("Cannot apply event " + event + " in state " + from);
    }
}
