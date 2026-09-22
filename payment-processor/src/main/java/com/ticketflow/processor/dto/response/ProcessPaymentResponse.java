package com.ticketflow.processor.dto.response;

public record ProcessPaymentResponse(
    boolean success,
    String transactionId
) {}
