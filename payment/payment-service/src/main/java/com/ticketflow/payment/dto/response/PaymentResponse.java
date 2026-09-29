package com.ticketflow.payment.dto.response;

public record PaymentResponse(
    Long paymentId,
    Long ticketId,
    String status,
    String transactionId
) {}
