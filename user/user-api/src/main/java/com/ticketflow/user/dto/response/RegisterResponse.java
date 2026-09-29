package com.ticketflow.user.dto.response;

public record RegisterResponse(
    Long id,
    String username,
    String email
) {}
