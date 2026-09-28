package com.ticketflow.ticket.api.dto.response;

public record ReservationResponse(
    Long ticketId,
    Long userId, 
    String status
) {}
