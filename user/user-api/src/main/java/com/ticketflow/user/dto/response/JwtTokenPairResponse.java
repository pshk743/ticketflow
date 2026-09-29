package com.ticketflow.user.dto.response;

public record JwtTokenPairResponse(
    String accessToken,
    String refreshToken
) {}
