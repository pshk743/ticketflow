package com.ticketflow.payment.dto.request;

import java.math.BigDecimal;

public record PaymentProcessRequest(
    Long ticketId,
    BigDecimal amount,
    String paymentMethod
) {}
