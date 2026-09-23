package com.ticketflow.payment.dto.response;

public record ProcessorPaymentResponse(
    boolean success,
    String transactionId
) {}
