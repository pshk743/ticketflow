package com.ticketflow.ticket.mapper;

import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.ticket.entity.TicketEntity;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class TicketMapper {

    public TicketResponse toTicketResponse(TicketEntity ticket) {
        Long secondsLeft = null;
        if (ticket.getReservedUntil() != null) {
            long sec = Duration.between(LocalDateTime.now(), ticket.getReservedUntil()).getSeconds();
            secondsLeft = Math.max(0L, sec);
        }

        return new TicketResponse(
                ticket.getId(),
                ticket.getConcert().getId(),
                ticket.getSeatNumber(),
                ticket.getPrice(),
                ticket.getStatus().toString(),
                ticket.getUserId(),
                ticket.getReservedUntil(),
                secondsLeft,
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
