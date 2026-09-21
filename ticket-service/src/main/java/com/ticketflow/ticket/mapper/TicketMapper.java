package com.ticketflow.ticket.mapper;

import com.ticketflow.ticket.dto.response.TicketResponse;
import com.ticketflow.ticket.entity.TicketEntity;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketResponse toResponse(TicketEntity ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getSeatNumber(),
                ticket.getSector(),
                ticket.getRowNumber(),
                ticket.getSeatInRow(),
                ticket.getPrice(),
                ticket.getStatus(),
                ticket.getUserId(),
                ticket.getConcert().getId(),
                ticket.getConcert().getName()
        );
    }
}
