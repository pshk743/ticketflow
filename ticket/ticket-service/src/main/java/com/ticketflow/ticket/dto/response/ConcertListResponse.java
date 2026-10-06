package com.ticketflow.ticket.dto.response;

import java.time.LocalDateTime;

public record ConcertListResponse(
        Long id,
        String name,
        String venue,
        LocalDateTime eventDate
) {}
