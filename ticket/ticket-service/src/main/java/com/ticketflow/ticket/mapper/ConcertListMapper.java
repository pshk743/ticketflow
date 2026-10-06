package com.ticketflow.ticket.mapper;

import com.ticketflow.ticket.dto.response.ConcertListResponse;
import com.ticketflow.ticket.entity.ConcertEntity;
import org.springframework.stereotype.Component;

@Component
public class ConcertListMapper {

    public ConcertListResponse toConcertListResponse(ConcertEntity concert) {
        return new ConcertListResponse(
                concert.getId(),
                concert.getName(),
                concert.getVenue(),
                concert.getEventDate()
        );
    }
}
