package com.ticketflow.processor.api.dto.response;

public record ProcessPaymentResponse(
        boolean success,
        String transactionId
) {}
