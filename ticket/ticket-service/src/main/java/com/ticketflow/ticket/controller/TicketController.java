package com.ticketflow.ticket.controller;

import com.ticketflow.ticket.api.dto.response.ReservationResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/mine")
    public List<TicketResponse> myTickets(@RequestHeader("X-User-Id") Long userId) {
        return ticketService.getMyTickets(userId);
    }

    @GetMapping("/{id}")
    public TicketResponse getTicket(@PathVariable("id") Long id) {
        return ticketService.getTicket(id);
    }

    @PostMapping("/{id}/reserve")
    public ReservationResponse reserveTicket(@PathVariable("id") Long ticketId,
                                             @RequestHeader("X-User-Id") Long userId) {
        return ticketService.reserve(ticketId, userId);
    }

    @PostMapping("/{id}/payment/start")
    public ReservationResponse startPayment(@PathVariable("id") Long ticketId) {
        return ticketService.startPayment(ticketId);
    }

    @PostMapping("/{id}/pay")
    public ReservationResponse payForTicket(@PathVariable("id") Long ticketId) {
        return ticketService.pay(ticketId);
    }

    @PostMapping("/{id}/payment/abort")
    public ReservationResponse abortPayment(@PathVariable("id") Long ticketId) {
        return ticketService.abortPayment(ticketId);
    }

    @PostMapping("/{id}/cancel")
    public void cancelReservation(@PathVariable("id") Long ticketId) {
        ticketService.cancel(ticketId);
    }
}
