package com.ticketflow.ticket.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketResponse(
    Long id,
    Long concertId,
    String seatNumber,
    BigDecimal price,
    String status,
    Long userId,
    LocalDateTime reservedUntil,
    Long reservationSecondsLeft,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
