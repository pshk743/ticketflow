package com.ticketflow.ticket.service;

import com.ticketflow.ticket.api.dto.request.ReserveTicketRequest;
import com.ticketflow.ticket.api.dto.response.ReservationResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.ticket.client.UserServiceClient;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketEvent;
import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.exception.TicketNotFoundException;
import com.ticketflow.ticket.exception.TicketAlreadyBookedException;
import com.ticketflow.ticket.mapper.ReservationMapper;
import com.ticketflow.ticket.mapper.TicketMapper;
import com.ticketflow.ticket.repository.TicketRepository;
import com.ticketflow.ticket.statemachine.TicketStateMachine;
import com.ticketflow.user.dto.response.UserResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j  
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketStateMachine stateMachine;
    private final TicketMapper ticketMapper;
    private final ReservationMapper reservationMapper;
    private final UserServiceClient userServiceClient;

    private static final int MINUTES_BEFORE_CONCERT = 10;

    @Transactional
    public ReservationResponse reserve(Long ticketId, ReserveTicketRequest request) {
        UserResponse user = userServiceClient.getUserById(request.userId());
        if (user == null) {
            log.warn("Ticket reservation failed: user not found - userId={}", request.userId());
            throw new IllegalStateException("User not found: " + request.userId());
        }
        
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (ticket.getStatus() != TicketState.AVAILABLE) {
            log.warn("Ticket reservation failed: ticket already booked - ticketId={}, status={}", ticketId, ticket.getStatus());
            throw new TicketAlreadyBookedException(ticketId);
        }

        if (isWithinMinutesBefore(ticket.getConcert().getEventDate(), MINUTES_BEFORE_CONCERT)) {
            log.warn("Ticket reservation failed: too close to concert - ticketId={}", ticketId);
            throw new IllegalStateException("Cannot reserve ticket within " + MINUTES_BEFORE_CONCERT + " minutes before concert");
        }

        stateMachine.apply(ticket, TicketEvent.RESERVE);
        ticket.setUserId(request.userId());
        ticketRepository.save(ticket);

        log.info("Ticket reserved: ticketId={}, userId={}", ticketId, request.userId());
        return reservationMapper.toReservationResponse(ticket);
    }

    @Transactional
    public ReservationResponse pay(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (ticket.getStatus() != TicketState.RESERVED) {
            log.warn("Payment failed: ticket not in RESERVED state - ticketId={}, status={}", ticketId, ticket.getStatus());
            throw new IllegalStateException("Ticket must be reserved before payment. Current status: " + ticket.getStatus());
        }

        stateMachine.apply(ticket, TicketEvent.PAY);
        ticketRepository.save(ticket);

        log.info("Payment processed: ticketId={}", ticketId);
        return reservationMapper.toReservationResponse(ticket);
    }

    @Transactional
    public void cancel(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (isWithinMinutesBefore(ticket.getConcert().getEventDate(), MINUTES_BEFORE_CONCERT)) {
            log.warn("Ticket cancellation failed: too close to concert - ticketId={}", ticketId);
            throw new IllegalStateException("Ticket cannot be cancelled within " + MINUTES_BEFORE_CONCERT + " minutes before concert");
        }

        stateMachine.apply(ticket, TicketEvent.CANCEL);
        ticketRepository.save(ticket);

        log.info("Ticket cancelled: ticketId={}", ticketId);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicket(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdWithConcert(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
        return ticketMapper.toResponse(ticket);
    }

    private boolean isWithinMinutesBefore(LocalDateTime eventDate, int minutes) {
        if (eventDate == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoffTime = eventDate.minusMinutes(minutes);
        return now.isAfter(cutoffTime) && now.isBefore(eventDate);
    }
}
