package com.ticketflow.ticket.service;

import com.ticketflow.ticket.dto.request.GenerateTicketsRequest;
import com.ticketflow.ticket.dto.response.ConcertResponse;
import com.ticketflow.ticket.dto.response.SeatResponse;
import com.ticketflow.ticket.entity.ConcertEntity;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.exception.ConcertNotFoundException;
import com.ticketflow.ticket.repository.ConcertRepository;
import com.ticketflow.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConcertService {

    private final ConcertRepository concertRepository;
    private final TicketRepository ticketRepository;
    
    private static final int MAX_TICKETS_PER_CONCERT = 100_000;

    @Transactional
    public ConcertResponse createConcert(String name, String venue, LocalDateTime eventDate) {
        ConcertEntity concert = new ConcertEntity();
        concert.setName(name);
        concert.setVenue(venue);
        concert.setEventDate(eventDate);

        ConcertEntity saved = concertRepository.save(concert);
        log.info("Created concert {} — {}", saved.getId(), saved.getName());
        
        return new ConcertResponse(
                saved.getId(),
                saved.getName(),
                saved.getVenue(),
                saved.getEventDate(),
                saved.getViews(),
                0L
        );
    }

    @Transactional
    public int generateTickets(Long concertId, GenerateTicketsRequest request) {
        log.info("Starting ticket generation for concert {} - sector: {}, rows: {}, seats: {}", 
            concertId, request.sector(), request.rows(), request.seatsInRow());

        ConcertEntity concert = concertRepository.findById(concertId)
                .orElseThrow(() -> new ConcertNotFoundException(concertId));

        if (ticketRepository.existsByConcertId(concertId)) {
            log.warn("Concert {} already has tickets", concertId);
            throw new IllegalStateException("Concert " + concertId + " already has tickets");
        }

        long totalTickets = (long) request.rows() * request.seatsInRow();
        if (totalTickets > MAX_TICKETS_PER_CONCERT) {
            log.warn("Ticket generation for concert {} exceeds max limit: {} > {}", 
                concertId, totalTickets, MAX_TICKETS_PER_CONCERT);
            throw new IllegalArgumentException(
                "Total tickets (" + totalTickets + ") exceeds maximum allowed (" + MAX_TICKETS_PER_CONCERT + ")"
            );
        }

        List<TicketEntity> tickets = new ArrayList<>();
        for (int row = 1; row <= request.rows(); row++) {
            for (int seat = 1; seat <= request.seatsInRow(); seat++) {
                TicketEntity ticket = new TicketEntity();
                ticket.setConcert(concert);
                ticket.setSector(request.sector());
                ticket.setRowNumber(row);
                ticket.setSeatInRow(seat);
                ticket.setSeatNumber(request.sector() + "-" + row + "-" + seat);
                ticket.setPrice(request.price());
                ticket.setStatus(TicketState.AVAILABLE);
                tickets.add(ticket);
            }
        }

        try {
            ticketRepository.saveAll(tickets);
            log.info("Successfully generated {} tickets for concert {}", tickets.size(), concertId);
            return tickets.size();
        } catch (DataAccessException e) {
            log.error("Failed to generate tickets for concert {}", concertId, e);
            throw new RuntimeException("Failed to generate tickets: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public List<SeatResponse> getSeats(Long concertId) {
        if (!concertRepository.existsById(concertId)) {
            throw new ConcertNotFoundException(concertId);
        }

        return ticketRepository
                .findByConcertIdOrderBySectorAscRowNumberAscSeatInRowAsc(concertId)
                .stream()
                .map(t -> new SeatResponse(
                        t.getId(),
                        t.getSector(),
                        t.getRowNumber(),
                        t.getSeatInRow(),
                        t.getStatus()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ConcertResponse getConcert(Long concertId) {
        ConcertEntity concert = concertRepository.findById(concertId)
                .orElseThrow(() -> new ConcertNotFoundException(concertId));

        long available = ticketRepository
                .countByConcertIdAndStatus(concertId, TicketState.AVAILABLE);

        return new ConcertResponse(
                concert.getId(),
                concert.getName(),
                concert.getVenue(),
                concert.getEventDate(),
                concert.getViews(),
                available
        );
    }

    @Transactional
    public void incrementViews(Long concertId) {
        concertRepository.incrementViews(concertId);
    }
}