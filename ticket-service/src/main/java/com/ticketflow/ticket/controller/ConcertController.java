package com.ticketflow.ticket.controller;

import com.ticketflow.ticket.dto.request.GenerateTicketsRequest;
import com.ticketflow.ticket.dto.response.ConcertResponse;
import com.ticketflow.ticket.dto.response.SeatResponse;
import com.ticketflow.ticket.service.ConcertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/concerts")
@RequiredArgsConstructor
public class ConcertController {

    private final ConcertService concertService;

    @PostMapping
    public ConcertResponse create(@RequestParam String name,
                                  @RequestParam(required = false) String venue,
                                  @RequestParam LocalDateTime eventDate) {
        return concertService.createConcert(name, venue, eventDate);
    }

    @PostMapping("/{id}/generate")
    public int generate(@PathVariable Long id,
                        @Valid @RequestBody GenerateTicketsRequest request) {
        return concertService.generateTickets(id, request);
    }

    @GetMapping("/{id}")
    public ConcertResponse get(@PathVariable Long id) {
        concertService.incrementViews(id);
        return concertService.getConcert(id);
    }

    @GetMapping("/{id}/seats")
    public List<SeatResponse> seats(@PathVariable Long id) {
        return concertService.getSeats(id);
    }
}