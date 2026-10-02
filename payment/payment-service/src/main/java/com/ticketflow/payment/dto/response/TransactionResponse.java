package com.ticketflow.payment.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
    Long ticketId,
    BigDecimal amount,
    String paymentMethod,
    boolean success,
    String transactionId,
    LocalDateTime createdAt
) {}
