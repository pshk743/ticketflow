package com.ticketflow.ticket.dto.response;

import java.time.LocalDateTime;

public record ConcertResponse(
        Long id,
        String name,
        String venue,
        LocalDateTime eventDate,
        Long views,
        long availableTickets
) {}
