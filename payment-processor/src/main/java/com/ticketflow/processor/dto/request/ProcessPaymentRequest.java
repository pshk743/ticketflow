package com.ticketflow.processor.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProcessPaymentRequest(
    @NotNull(message = "Ticket ID cannot be null")
    @Positive(message = "Ticket ID must be positive")
    Long ticketId,
    
    @NotNull(message = "Amount cannot be null")
    @DecimalMin(value = "0.01", message = "Amount must be at least 0.01")
    @DecimalMax(value = "999999.99", message = "Amount cannot exceed 999999.99")
    BigDecimal amount,
    
    @NotBlank(message = "Payment method cannot be blank")
    String paymentMethod
) {}
