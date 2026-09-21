package com.ticketflow.ticket.controller;

import com.ticketflow.ticket.dto.response.TicketResponse;
import com.ticketflow.ticket.service.TicketService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping("/{id}/reserve")
    public TicketResponse reserve(
            @PathVariable @NotNull(message = "Ticket ID cannot be null") Long id,
            @RequestParam @NotNull(message = "User ID cannot be null") 
            @Min(value = 1, message = "User ID must be positive") Long userId) {
        return ticketService.reserve(id, userId);
    }

    @PostMapping("/{id}/pay")
    public TicketResponse pay(@PathVariable @NotNull(message = "Ticket ID cannot be null") Long id) {
        return ticketService.pay(id);
    }

    @PostMapping("/{id}/cancel")
    public TicketResponse cancel(@PathVariable @NotNull(message = "Ticket ID cannot be null") Long id) {
        return ticketService.cancel(id);
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable @NotNull(message = "Ticket ID cannot be null") Long id) {
        return ticketService.getTicket(id);
    }

    @GetMapping("/user/{userId}")
    public List<TicketResponse> getUserTickets(
            @PathVariable @NotNull(message = "User ID cannot be null") 
            @Min(value = 1, message = "User ID must be positive") Long userId) {
        return ticketService.getUserTickets(userId);
    }
}