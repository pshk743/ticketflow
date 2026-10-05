package com.ticketflow.payment.client;

import com.ticketflow.payment.exception.DownstreamServiceException;
import com.ticketflow.ticket.api.client.TicketClient;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketServiceClient {

    private final TicketClient ticketClient;

    @CircuitBreaker(name = "ticket-service", fallbackMethod = "getTicketFallback")
    public TicketResponse getTicket(Long ticketId) {
        log.debug("Getting ticket by id: {}", ticketId);
        return ticketClient.getTicket(ticketId);
    }

    @CircuitBreaker(name = "ticket-service", fallbackMethod = "payForTicketFallback")
    public void payForTicket(Long ticketId) {
        log.debug("Updating ticket {} status to PAID", ticketId);
        ticketClient.payForTicket(ticketId);
    }

    private TicketResponse getTicketFallback(Long ticketId, Exception ex) {
        log.warn("Ticket service temporarily unavailable for ticketId: {}, error: {}", ticketId, ex.getMessage());
        throw new DownstreamServiceException("ticket-service", "Ticket service temporarily unavailable", ex);
    }

    private void payForTicketFallback(Long ticketId, Exception ex) {
        log.warn("Ticket service temporarily unavailable for ticketId: {}, error: {}", ticketId, ex.getMessage());
        throw new DownstreamServiceException("ticket-service", "Ticket service temporarily unavailable", ex);
    }
}