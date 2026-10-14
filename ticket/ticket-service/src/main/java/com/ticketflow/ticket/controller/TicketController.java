package com.ticketflow.ticket.controller;

import com.ticketflow.ticket.dto.request.ReserveTicketRequest;
import com.ticketflow.ticket.api.dto.response.ReservationResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.ticket.exception.ForbiddenAccessException;
import com.ticketflow.ticket.exception.InvalidTicketDataException;
import com.ticketflow.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/{id}")
    public TicketResponse getTicket(@PathVariable("id") Long id) {
        return ticketService.getTicket(id);
    }

    @PostMapping("/{id}/reserve")
    public ReservationResponse reserveTicket(@PathVariable("id") Long ticketId,
                                             @RequestBody(required = false) ReserveTicketRequest request,
                                             @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {
        Long userId = resolveUserId(currentUserId, request != null ? request.userId() : null);
        return ticketService.reserve(ticketId, new ReserveTicketRequest(userId));
    }

    @PostMapping("/{id}/pay")
    public ReservationResponse payForTicket(@PathVariable("id") Long ticketId) {
        return ticketService.pay(ticketId);
    }

    @PostMapping("/{id}/cancel")
    public void cancelReservation(@PathVariable("id") Long ticketId) {
        ticketService.cancel(ticketId);
    }

    private Long resolveUserId(Long currentUserId, Long requestUserId) {
        if (currentUserId != null) {
            if (requestUserId != null && !currentUserId.equals(requestUserId)) {
                log.warn("User {} tried to reserve ticket as user {}", currentUserId, requestUserId);
                throw new ForbiddenAccessException("You can only reserve tickets for your own account");
            }
            return currentUserId;
        }
        if (requestUserId == null) {
            throw new InvalidTicketDataException("userId is required");
        }
        return requestUserId;
    }
}
