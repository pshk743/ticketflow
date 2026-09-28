package com.ticketflow.ticket.api.dto.request;

import jakarta.validation.constraints.NotNull;

public record ReserveTicketRequest(
    @NotNull Long userId
) {}
