package com.ticketflow.ticket.mapper;

import com.ticketflow.ticket.dto.response.ConcertResponse;
import com.ticketflow.ticket.entity.ConcertEntity;
import org.springframework.stereotype.Component;

@Component
public class ConcertMapper {

    public ConcertResponse toResponse(ConcertEntity concert, long availableTickets) {
        return new ConcertResponse(
                concert.getId(),
                concert.getName(),
                concert.getVenue(),
                concert.getEventDate(),
                concert.getViews(),
                availableTickets
        );
    }
}
