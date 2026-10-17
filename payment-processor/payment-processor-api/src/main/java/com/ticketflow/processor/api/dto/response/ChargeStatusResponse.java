package com.ticketflow.processor.api.dto.response;

public record ChargeStatusResponse(
        boolean found,
        Boolean success,
        String transactionId
) {}
