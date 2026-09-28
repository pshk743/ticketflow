package com.ticketflow.ticket.controller;

import com.ticketflow.ticket.api.client.TicketClient;
import com.ticketflow.ticket.api.dto.request.ReserveTicketRequest;
import com.ticketflow.ticket.api.dto.response.ReservationResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController implements TicketClient {

    private final TicketService ticketService;

    @Override
    @GetMapping("/{id}")
    public TicketResponse getTicket(@PathVariable("id") Long id) {
        return ticketService.getTicket(id);
    }

    @Override
    @PostMapping("/{id}/reserve")
    public ReservationResponse reserveTicket(@PathVariable("id") Long ticketId,
                                             @RequestBody ReserveTicketRequest request) {
        return ticketService.reserve(ticketId, request);
    }

    @Override
    @PostMapping("/{id}/pay")
    public ReservationResponse payForTicket(@PathVariable("id") Long ticketId) {
        return ticketService.pay(ticketId);
    }

    @Override
    @PostMapping("/{id}/cancel")
    public void cancelReservation(@PathVariable("id") Long ticketId) {
        ticketService.cancel(ticketId);
    }
}
