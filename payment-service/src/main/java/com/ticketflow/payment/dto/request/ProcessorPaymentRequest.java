package com.ticketflow.payment.dto.request;

import java.math.BigDecimal;

public record ProcessorPaymentRequest(
    Long ticketId,
    BigDecimal amount,
    String paymentMethod
) {}
