package com.ticketflow.user.dto.response;

public record LoginResponse(
    String token,
    Long userId,
    String username
) {}
