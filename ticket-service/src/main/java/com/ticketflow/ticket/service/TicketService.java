package com.ticketflow.ticket.service;

import com.ticketflow.ticket.client.PaymentClient;
import com.ticketflow.ticket.dto.request.PaymentRequest;
import com.ticketflow.ticket.dto.response.PaymentResponse;
import com.ticketflow.ticket.dto.response.TicketResponse;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketEvent;
import com.ticketflow.ticket.exception.TicketNotFoundException;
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
    private final PaymentClient paymentClient;

    private static final int MINUTES_BEFORE_CONCERT = 10;

    @Transactional
    public TicketResponse reserve(Long ticketId, Long userId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

            if (isWithinMinutesBefore(ticket.getConcert().getEventDate(), MINUTES_BEFORE_CONCERT)) {
            throw new IllegalStateException("Cannot reserve ticket within " + MINUTES_BEFORE_CONCERT + " minutes before concert");
        }

        stateMachine.apply(ticket, TicketEvent.RESERVE);
        ticket.setUserId(userId);
        ticketRepository.save(ticket);

        log.info("Reserved ticket {} for user {}", ticketId, userId);
        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse pay(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        log.info("Processing payment for ticket {}", ticketId);

        PaymentResponse paymentResponse = paymentClient.processPayment(
            new PaymentRequest(
                ticketId,
                ticket.getPrice(),
                "CARD"
            )
        );
        
        if (!paymentResponse.success()) {
            log.error("Payment failed for ticket {}", ticketId);
            throw new IllegalStateException("Payment processing failed");
        }
        
        log.info("Payment successful: {}", paymentResponse.transactionId());
        
        stateMachine.apply(ticket, TicketEvent.PAY);
        ticketRepository.save(ticket);

        log.info("Paid ticket {}", ticketId);
        return ticketMapper.toResponse(ticket);
    }

    @Transactional
    public TicketResponse cancel(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));

        if (!isWithinMinutesBefore(ticket.getConcert().getEventDate(), MINUTES_BEFORE_CONCERT)) {
            throw new IllegalStateException("Ticket can only be cancelled within " + MINUTES_BEFORE_CONCERT + " minutes before concert");
        }

        stateMachine.apply(ticket, TicketEvent.CANCEL);
        ticketRepository.save(ticket);

        log.info("Cancelled ticket {}", ticketId);
        return ticketMapper.toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public TicketResponse getTicket(Long ticketId) {
        TicketEntity ticket = ticketRepository.findByIdWithConcert(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
        return ticketMapper.toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getUserTickets(Long userId) {
        return ticketRepository.findByUserIdWithConcert(userId).stream()
                .map(ticketMapper::toResponse)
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