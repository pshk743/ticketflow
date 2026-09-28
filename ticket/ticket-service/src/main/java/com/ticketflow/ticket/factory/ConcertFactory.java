package com.ticketflow.ticket.factory;

import com.ticketflow.ticket.dto.request.ConcertCreateRequest;
import com.ticketflow.ticket.entity.ConcertEntity;
import org.springframework.stereotype.Component;

@Component
public class ConcertFactory {

    public ConcertEntity createConcert(ConcertCreateRequest request) {
        ConcertEntity concert = new ConcertEntity();
        concert.setName(request.name());
        concert.setVenue(request.venue());
        concert.setEventDate(request.eventDate());
        return concert;
    }
}
