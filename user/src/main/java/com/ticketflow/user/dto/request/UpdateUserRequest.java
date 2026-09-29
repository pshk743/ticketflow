package com.ticketflow.user.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UpdateUserRequest(
    String username,
    String email
) {}
