package com.ticketflow.ticket.client;

import com.ticketflow.user.client.UserClient;
import com.ticketflow.user.dto.response.UserResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserServiceClient {

    private final UserClient userClient;

    @CircuitBreaker(name = "user-service", fallbackMethod = "getUserFallback")
    public UserResponse getUserById(Long userId) {
        log.debug("Getting user by id: {}", userId);
        return userClient.getUserById(userId);
    }

    private UserResponse getUserFallback(Long userId, Exception ex) {
        log.error("User service fallback triggered for userId: {}, error: {}", userId, ex.getMessage());
        throw new RuntimeException("User service is temporarily unavailable. Cannot validate user for ticket reservation. Please try again later");
    }
}