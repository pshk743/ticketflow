package com.ticketflow.ticket.service;

import com.ticketflow.ticket.api.dto.response.ReservationResponse;
import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.ticket.client.UserServiceClient;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketEvent;
import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.exception.TicketNotFoundException;
import com.ticketflow.ticket.mapper.ReservationMapper;
import com.ticketflow.ticket.mapper.TicketMapper;
import com.ticketflow.ticket.repository.TicketRepository;
import com.ticketflow.ticket.statemachine.TicketStateMachine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketStateMachine stateMachine;
    private final TicketMapper ticketMapper;
    private final ReservationMapper reservationMapper;
    private final UserServiceClient userServiceClient;
    private final TicketReservationService ticketReservationService;

    private static final int MINUTES_BEFORE_CONCERT = 10;

    public ReservationResponse reserve(Long ticketId, Long userId) {
        userServiceClient.getUserById(userId);
        return ticketReservationService.reserveTicket(ticketId, userId);
    }

    @Transactional
    public ReservationResponse startPayment(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (ticket.getStatus() != TicketState.RESERVED) {
            log.warn("Start payment failed: ticket not RESERVED - ticketId={}, status={}", ticketId, ticket.getStatus());
            throw new IllegalStateException("Ticket must be reserved before payment. Current status: " + ticket.getStatus());
        }

        if (ticket.getReservedUntil() != null && !ticket.getReservedUntil().isAfter(LocalDateTime.now())) {
            stateMachine.apply(ticket, TicketEvent.EXPIRE);
            ticketRepository.save(ticket);
            log.warn("Start payment failed: reservation expired - ticketId={}", ticketId);
            throw new IllegalStateException("Reservation expired after hold period. Please reserve the ticket again.");
        }

        stateMachine.apply(ticket, TicketEvent.START_PAYMENT);
        ticketRepository.save(ticket);

        log.info("Payment started, ticket PENDING: ticketId={}", ticketId);
        return reservationMapper.toReservationResponse(ticket);
    }

    @Transactional
    public ReservationResponse pay(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (ticket.getStatus() == TicketState.PAID) {
            return reservationMapper.toReservationResponse(ticket);
        }

        if (ticket.getStatus() != TicketState.PENDING) {
            log.warn("Payment failed: ticket not in PENDING state - ticketId={}, status={}", ticketId, ticket.getStatus());
            throw new IllegalStateException("Ticket must be in PENDING payment state. Current status: " + ticket.getStatus());
        }

        stateMachine.apply(ticket, TicketEvent.PAY);
        ticketRepository.save(ticket);

        log.info("Payment processed: ticketId={}", ticketId);
        return reservationMapper.toReservationResponse(ticket);
    }

    @Transactional
    public ReservationResponse abortPayment(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (ticket.getStatus() == TicketState.RESERVED) {
            return reservationMapper.toReservationResponse(ticket);
        }

        if (ticket.getStatus() != TicketState.PENDING) {
            log.warn("Abort payment failed: ticket not PENDING - ticketId={}, status={}", ticketId, ticket.getStatus());
            throw new IllegalStateException("Only a pending payment can be aborted. Current status: " + ticket.getStatus());
        }

        stateMachine.apply(ticket, TicketEvent.ABORT_PAYMENT);
        ticketRepository.save(ticket);

        log.info("Payment aborted, ticket RESERVED again: ticketId={}", ticketId);
        return reservationMapper.toReservationResponse(ticket);
    }

    @Transactional
    public void cancel(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (ticket.getStatus() != TicketState.RESERVED) {
            log.warn("Cancel reservation failed: ticket not reserved - ticketId={}, status={}",
                    ticketId, ticket.getStatus());
            throw new IllegalStateException(
                    "Only a reserved ticket can be cancelled. Current status: " + ticket.getStatus());
        }

        if (isWithinMinutesBefore(ticket.getConcert().getEventDate(), MINUTES_BEFORE_CONCERT)) {
            log.warn("Ticket cancellation failed: too close to concert - ticketId={}", ticketId);
            throw new IllegalStateException("Ticket cannot be cancelled within " + MINUTES_BEFORE_CONCERT + " minutes before concert");
        }

        stateMachine.apply(ticket, TicketEvent.CANCEL);
        ticketRepository.save(ticket);

        log.info("Reservation cancelled, ticket available again: ticketId={}", ticketId);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicket(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdWithConcert(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
        return ticketMapper.toTicketResponse(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getMyTickets(Long userId) {
        return ticketRepository.findByUserIdWithConcert(userId).stream()
                .map(ticketMapper::toTicketResponse)
                .toList();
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
