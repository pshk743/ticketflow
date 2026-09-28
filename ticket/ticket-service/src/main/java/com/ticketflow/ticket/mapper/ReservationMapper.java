package com.ticketflow.ticket.mapper;

import com.ticketflow.ticket.api.dto.response.ReservationResponse;
import com.ticketflow.ticket.entity.TicketEntity;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationResponse toReservationResponse(TicketEntity ticket) {
        return new ReservationResponse(
                ticket.getId(),
                ticket.getUserId(),
                ticket.getStatus().name()
        );
    }
}
