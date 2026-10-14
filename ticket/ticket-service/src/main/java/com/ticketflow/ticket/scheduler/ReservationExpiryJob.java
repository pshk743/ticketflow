package com.ticketflow.ticket.scheduler;

import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketEvent;
import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.repository.TicketRepository;
import com.ticketflow.ticket.statemachine.TicketStateMachine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationExpiryJob {

    private final TicketRepository ticketRepository;
    private final TicketStateMachine stateMachine;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void releaseExpired() {
        List<TicketEntity> expired = ticketRepository.findExpiredReservationsForUpdate(
                TicketState.RESERVED,
                LocalDateTime.now()
        );

        for (TicketEntity ticket : expired) {
            stateMachine.apply(ticket, TicketEvent.EXPIRE);
            ticketRepository.save(ticket);
        }

        if (!expired.isEmpty()) {
            log.info("Released {} expired reservations via EXPIRE", expired.size());
        }
    }
}
