package com.ticketflow.payment.dto.response;

public record PaymentResponse(
    boolean success,
    String transactionId
) {}