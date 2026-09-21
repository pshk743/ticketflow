package com.ticketflow.ticket.dto.response;

import com.ticketflow.ticket.enums.TicketState;

import java.math.BigDecimal;

public record TicketResponse(
        Long id,
        String seatNumber,
        String sector,
        Integer rowNumber,
        Integer seatInRow,
        BigDecimal price,
        TicketState status,
        Long userId,
        Long concertId,
        String concertName
) {}