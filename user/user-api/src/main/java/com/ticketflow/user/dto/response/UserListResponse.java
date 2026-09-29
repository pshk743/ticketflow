package com.ticketflow.user.dto.response;

import java.time.LocalDateTime;

public record UserListResponse(
    Long id,
    String username,
    String email,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
