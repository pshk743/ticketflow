package com.ticketflow.ticket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;

import java.time.LocalDateTime;

public record ConcertCreateRequest(
        @NotBlank(message = "Concert name is required")
        String name,
        
        @NotBlank(message = "Venue is required")
        String venue,
        
        @NotNull(message = "Event date is required")
        @Future(message = "Event date must be in the future")
        LocalDateTime eventDate
) {}
