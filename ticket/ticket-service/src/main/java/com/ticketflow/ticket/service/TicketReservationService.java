package com.ticketflow.ticket.service;

import com.ticketflow.ticket.api.dto.response.ReservationResponse;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketEvent;
import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.exception.TicketAlreadyBookedException;
import com.ticketflow.ticket.exception.TicketNotFoundException;
import com.ticketflow.ticket.mapper.ReservationMapper;
import com.ticketflow.ticket.repository.TicketRepository;
import com.ticketflow.ticket.statemachine.TicketStateMachine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketReservationService {

    private final TicketRepository ticketRepository;
    private final TicketStateMachine stateMachine;
    private final ReservationMapper reservationMapper;

    private static final int MINUTES_BEFORE_CONCERT = 10;

    @Transactional
    public ReservationResponse reserveTicket(Long ticketId, Long userId) {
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
        ticket.setUserId(userId);
        ticketRepository.save(ticket);

        log.info("Ticket reserved: ticketId={}, userId={}", ticketId, userId);
        return reservationMapper.toReservationResponse(ticket);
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
