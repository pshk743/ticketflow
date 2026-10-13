package com.ticketflow.payment.client;

import com.ticketflow.payment.exception.DownstreamServiceException;
import com.ticketflow.payment.exception.InvalidPaymentDataException;
import com.ticketflow.user.client.UserClient;
import com.ticketflow.user.dto.response.UserResponse;
import feign.FeignException;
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
        try {
            return userClient.getUserById(userId);
        } catch (FeignException.NotFound ex) {
            log.warn("User not found: userId={}", userId);
            throw new InvalidPaymentDataException("User not found: " + userId);
        }
    }

    private UserResponse getUserFallback(Long userId, Exception ex) {
        log.warn("User service temporarily unavailable for userId: {}, error: {}", userId, ex.getMessage());
        throw new DownstreamServiceException("user-service", "User service temporarily unavailable", ex);
    }
}
