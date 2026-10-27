package com.ticketflow.user.dto.response;

public record LoginResponse(
    String token,
    String refreshToken,
    Long userId,
    String username
) {}
