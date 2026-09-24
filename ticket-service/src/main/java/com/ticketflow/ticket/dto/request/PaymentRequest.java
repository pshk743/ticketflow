package com.ticketflow.ticket.dto.request;

import java.math.BigDecimal;

public record PaymentRequest(
        Long ticketId,
        BigDecimal amount,
        String method
) {}
