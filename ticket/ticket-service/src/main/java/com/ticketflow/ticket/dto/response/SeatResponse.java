package com.ticketflow.ticket.dto.response;

import com.ticketflow.ticket.enums.TicketState;

public record SeatResponse(
        Long id,
        String sector,
        Integer rowNumber,
        Integer seatInRow,
        TicketState status
) {}
