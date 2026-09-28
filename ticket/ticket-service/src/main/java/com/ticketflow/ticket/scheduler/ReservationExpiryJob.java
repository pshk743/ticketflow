package com.ticketflow.ticket.scheduler;

import com.ticketflow.ticket.enums.TicketState;
import com.ticketflow.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationExpiryJob {

    private final TicketRepository ticketRepository;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void releaseExpired() {
        int count = ticketRepository.releaseExpiredReservations(
                TicketState.RESERVED,
                TicketState.AVAILABLE,
                LocalDateTime.now()
        );
        if (count > 0) {
            log.info("Released {} expired reservations", count);
        }
    }
}
