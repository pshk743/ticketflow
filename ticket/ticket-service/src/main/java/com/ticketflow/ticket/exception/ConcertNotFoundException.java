package com.ticketflow.ticket.exception;

public class ConcertNotFoundException extends RuntimeException {
    public ConcertNotFoundException(Long concertId) {
        super("Concert not found: " + concertId);
    }
}
