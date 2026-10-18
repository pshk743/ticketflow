package com.ticketflow.payment.client;

import com.ticketflow.payment.exception.DownstreamServiceException;
import com.ticketflow.payment.exception.InvalidPaymentDataException;
import com.ticketflow.ticket.api.client.TicketClient;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import feign.FeignException;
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
        try {
            return ticketClient.getTicket(ticketId);
        } catch (FeignException.NotFound ex) {
            log.warn("Ticket not found: ticketId={}", ticketId);
            throw new InvalidPaymentDataException("Ticket not found: " + ticketId);
        }
    }

    @CircuitBreaker(name = "ticket-service", fallbackMethod = "startPaymentFallback")
    public void startPayment(Long ticketId) {
        log.debug("Starting payment for ticket {}", ticketId);
        ticketClient.startPayment(ticketId);
    }

    @CircuitBreaker(name = "ticket-service", fallbackMethod = "payForTicketFallback")
    public void payForTicket(Long ticketId) {
        log.debug("Updating ticket {} status to PAID", ticketId);
        ticketClient.payForTicket(ticketId);
    }

    @CircuitBreaker(name = "ticket-service", fallbackMethod = "abortPaymentFallback")
    public void abortPayment(Long ticketId) {
        log.debug("Aborting payment for ticket {}", ticketId);
        ticketClient.abortPayment(ticketId);
    }

    private TicketResponse getTicketFallback(Long ticketId, Exception ex) {
        log.warn("Ticket service temporarily unavailable for ticketId: {}, error: {}", ticketId, ex.getMessage());
        throw new DownstreamServiceException("ticket-service", "Ticket service temporarily unavailable", ex);
    }

    private void startPaymentFallback(Long ticketId, Exception ex) {
        log.warn("Ticket service temporarily unavailable for startPayment ticketId: {}, error: {}", ticketId, ex.getMessage());
        throw new DownstreamServiceException("ticket-service", "Ticket service temporarily unavailable", ex);
    }

    private void payForTicketFallback(Long ticketId, Exception ex) {
        log.warn("Ticket service temporarily unavailable for ticketId: {}, error: {}", ticketId, ex.getMessage());
        throw new DownstreamServiceException("ticket-service", "Ticket service temporarily unavailable", ex);
    }

    private void abortPaymentFallback(Long ticketId, Exception ex) {
        log.warn("Ticket service temporarily unavailable for abortPayment ticketId: {}, error: {}", ticketId, ex.getMessage());
        throw new DownstreamServiceException("ticket-service", "Ticket service temporarily unavailable", ex);
    }
}
