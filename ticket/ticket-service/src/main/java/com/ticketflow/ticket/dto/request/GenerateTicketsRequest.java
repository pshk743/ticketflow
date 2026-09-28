package com.ticketflow.ticket.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record GenerateTicketsRequest(

        @NotBlank(message = "Sector cannot be blank")
        String sector,

        @NotNull(message = "Rows cannot be null")
        @Min(value = 1, message = "Rows must be at least 1")
        @Max(value = 100, message = "Rows cannot exceed 100")
        Integer rows,

        @NotNull(message = "Seats cannot be null")
        @Min(value = 1, message = "Seats must be at least 1")
        @Max(value = 100, message = "Seats cannot exceed 100")
        Integer seatsInRow,

        @NotNull(message = "Price cannot be null")
        @DecimalMin(value = "0.01", message = "Price must be at least 0.01")
        @DecimalMax(value = "10000.00", message = "Price cannot exceed 10000.00")
        BigDecimal price
) {}
