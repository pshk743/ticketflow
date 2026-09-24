package com.ticketflow.ticket.dto.response;

public record PaymentResponse(
        boolean success,
        String transactionId
) {}
