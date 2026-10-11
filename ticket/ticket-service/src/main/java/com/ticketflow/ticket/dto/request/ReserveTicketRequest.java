package com.ticketflow.ticket.dto.request;

import jakarta.validation.constraints.NotNull;

public record ReserveTicketRequest(
    @NotNull Long userId
) {}
