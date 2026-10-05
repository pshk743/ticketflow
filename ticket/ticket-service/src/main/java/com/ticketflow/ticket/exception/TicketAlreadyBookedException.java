package com.ticketflow.ticket.exception;

public class TicketAlreadyBookedException extends RuntimeException {
    public TicketAlreadyBookedException(Long ticketId) {
        super("Ticket already booked: " + ticketId);
    }
}
