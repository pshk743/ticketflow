package com.ticketflow.ticket.mapper;

import com.ticketflow.ticket.api.dto.response.TicketResponse;
import com.ticketflow.ticket.entity.TicketEntity;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketResponse toTicketResponse(TicketEntity ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getConcert().getId(),
                ticket.getSeatNumber(),
                ticket.getPrice(),
                ticket.getStatus().toString(),
                ticket.getUserId(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}
