package com.ticketflow.ticket.statemachine;

import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketEvent;
import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.exception.InvalidStateTransitionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class TicketStateMachine {

    private final int reservationTtlMinutes;

    public TicketStateMachine(
            @Value("${app.reservation.ttl-minutes:10}") int reservationTtlMinutes) {
        this.reservationTtlMinutes = reservationTtlMinutes;
    }

    private static final Map<TicketState, Map<TicketEvent, TicketState>> TRANSITIONS = Map.of(
            TicketState.AVAILABLE, Map.of(
                    TicketEvent.RESERVE, TicketState.RESERVED
            ),
            TicketState.RESERVED, Map.of(
                    TicketEvent.START_PAYMENT, TicketState.PENDING,
                    TicketEvent.CANCEL, TicketState.AVAILABLE,
                    TicketEvent.EXPIRE, TicketState.AVAILABLE
            ),
            TicketState.PENDING, Map.of(
                    TicketEvent.PAY, TicketState.PAID,
                    TicketEvent.ABORT_PAYMENT, TicketState.RESERVED
            ),
            TicketState.PAID, Map.of(),
            TicketState.CANCELLED, Map.of()
    );

    public void apply(TicketEntity ticket, TicketEvent event) {
        TicketState current = ticket.getStatus();
        TicketState next = TRANSITIONS
                .getOrDefault(current, Map.of())
                .get(event);

        if (next == null) {
            throw new InvalidStateTransitionException(current, event);
        }

        ticket.setStatus(next);
        applySideEffects(ticket, event);
    }

    private void applySideEffects(TicketEntity ticket, TicketEvent event) {
        switch (event) {
            case RESERVE:
            case START_PAYMENT:
            case ABORT_PAYMENT:
                ticket.setReservedUntil(LocalDateTime.now().plusMinutes(reservationTtlMinutes));
                break;
            case PAY:
                ticket.setReservedUntil(null);
                break;
            case CANCEL:
            case EXPIRE:
                ticket.setUserId(null);
                ticket.setReservedUntil(null);
                break;
            default:
                break;
        }
    }
}
