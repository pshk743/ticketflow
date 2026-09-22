package com.ticketflow.processor.model;

public record PaymentResult(
    boolean success,
    String transactionId
) {}
