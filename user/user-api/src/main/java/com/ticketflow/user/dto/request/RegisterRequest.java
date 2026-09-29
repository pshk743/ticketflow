package com.ticketflow.user.dto.request;

public record RegisterRequest(
    String username,
    String email,
    String password
) {}
