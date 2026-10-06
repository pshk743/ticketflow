package com.ticketflow.ticket.service;

import com.ticketflow.ticket.cache.ConcertCacheService;
import com.ticketflow.ticket.dto.request.ConcertCreateRequest;
import com.ticketflow.ticket.dto.request.GenerateTicketsRequest;
import com.ticketflow.ticket.dto.response.ConcertListResponse;
import com.ticketflow.ticket.dto.response.ConcertResponse;
import com.ticketflow.ticket.dto.response.SeatResponse;
import com.ticketflow.ticket.entity.ConcertEntity;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.exception.ConcertNotFoundException;
import com.ticketflow.ticket.factory.ConcertFactory;
import com.ticketflow.ticket.factory.TicketFactory;
import com.ticketflow.ticket.mapper.ConcertMapper;
import com.ticketflow.ticket.mapper.ConcertListMapper;
import com.ticketflow.ticket.mapper.SeatMapper;
import com.ticketflow.ticket.repository.ConcertRepository;
import com.ticketflow.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConcertService {

    private final ConcertRepository concertRepository;
    private final TicketRepository ticketRepository;
    private final ConcertMapper concertMapper;
    private final ConcertListMapper concertListMapper;
    private final SeatMapper seatMapper;
    private final ConcertFactory concertFactory;
    private final TicketFactory ticketFactory;
    private final ConcertCacheService concertCacheService;
    
    private static final int MAX_TICKETS_PER_CONCERT = 100_000;

    @Transactional
    public ConcertResponse createConcert(ConcertCreateRequest request) {
        ConcertEntity concert = concertFactory.createConcert(request);
        ConcertEntity saved = concertRepository.save(concert);
        log.info("Created concert {} — {}", saved.getId(), saved.getName());
        concertCacheService.evictAll();
        return concertMapper.toResponse(saved, 0);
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
                TicketEntity ticket = ticketFactory.createTicket(concert, request, row, seat);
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
                .map(seatMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ConcertResponse getConcert(Long concertId) {
        ConcertEntity concert = concertRepository.findById(concertId)
                .orElseThrow(() -> new ConcertNotFoundException(concertId));

        long available = ticketRepository
                .countByConcertIdAndStatus(concertId, TicketState.AVAILABLE);

        return concertMapper.toResponse(concert, available);
    }

    @Transactional(readOnly = true)
    public List<ConcertListResponse> getAllConcerts() {
        return concertCacheService.getAll().orElseGet(() -> {
            List<ConcertListResponse> list = concertRepository.findAll().stream()
                    .map(concertListMapper::toConcertListResponse)
                    .collect(Collectors.toList());
            concertCacheService.putAll(list);
            return list;
        });
    }

}
