package com.ticketflow.ticket.dto.response;

public record SeatResponse(
        Long id,
        String sector,
        Integer rowNumber,
        Integer seatInRow,
        boolean available
) {}
