package com.ticketflow.ticket.factory;

import com.ticketflow.ticket.dto.request.GenerateTicketsRequest;
import com.ticketflow.ticket.entity.ConcertEntity;
import com.ticketflow.ticket.entity.TicketEntity;
import com.ticketflow.ticket.enums.TicketState;
import org.springframework.stereotype.Component;

@Component
public class TicketFactory {

    public TicketEntity createTicket(ConcertEntity concert, GenerateTicketsRequest request, int row, int seat) {
        TicketEntity ticket = new TicketEntity();
        ticket.setConcert(concert);
        ticket.setSector(request.sector());
        ticket.setRowNumber(row);
        ticket.setSeatInRow(seat);
        ticket.setSeatNumber(request.sector() + "-" + row + "-" + seat);
        ticket.setPrice(request.price());
        ticket.setStatus(TicketState.AVAILABLE);
        return ticket;
    }
}
