package com.ticketflow.ticket.controller;

import com.ticketflow.ticket.dto.request.ConcertCreateRequest;
import com.ticketflow.ticket.dto.request.GenerateTicketsRequest;
import com.ticketflow.ticket.dto.response.ConcertListResponse;
import com.ticketflow.ticket.dto.response.ConcertResponse;
import com.ticketflow.ticket.dto.response.SeatResponse;
import com.ticketflow.ticket.service.ConcertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/concerts")
@RequiredArgsConstructor
public class ConcertController {

    private final ConcertService concertService;

    @PostMapping
    public ConcertResponse create(@Valid @RequestBody ConcertCreateRequest request) {
        return concertService.createConcert(request);
    }

    @PostMapping("/{id}/generate")
    public int generate(@PathVariable Long id,
                        @Valid @RequestBody GenerateTicketsRequest request) {
        return concertService.generateTickets(id, request);
    }

    @GetMapping("/{id}")
    public ConcertResponse get(@PathVariable Long id) {
        return concertService.getConcert(id);
    }

    @GetMapping
    public List<ConcertListResponse> getAll() {
        return concertService.getAllConcerts();
    }

    @GetMapping("/{id}/seats")
    public List<SeatResponse> seats(@PathVariable Long id) {
        return concertService.getSeats(id);
    }
}
