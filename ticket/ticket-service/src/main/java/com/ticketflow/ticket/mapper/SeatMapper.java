package com.ticketflow.ticket.mapper;

import com.ticketflow.ticket.dto.response.SeatResponse;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketState;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {

    public SeatResponse toSeatResponse(TicketEntity ticket) {
        return new SeatResponse(
                ticket.getId(),
                ticket.getSector(),
                ticket.getRowNumber(),
                ticket.getSeatInRow(),
                ticket.getStatus() == TicketState.AVAILABLE
        );
    }
}
