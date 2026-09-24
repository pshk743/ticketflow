package com.ticketflow.payment.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponse {
    private Long ticketId;
    private BigDecimal amount;
    private String paymentMethod;
    private boolean success;
    private String transactionId;
    private LocalDateTime createdAt;
}
