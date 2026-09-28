package com.ticketflow.processor.api.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ProcessPaymentRequest(
    @NotNull Long ticketId,
    @NotNull @Positive BigDecimal amount,
    @NotNull String method
) {}
