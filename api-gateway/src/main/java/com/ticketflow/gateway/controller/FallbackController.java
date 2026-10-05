package com.ticketflow.gateway.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @RequestMapping("/user-service")
    public ResponseEntity<String> userServiceFallback() {
        log.warn("User service fallback triggered");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("User service is temporarily unavailable, please try again later");
    }

    @RequestMapping("/ticket-service")
    public ResponseEntity<String> ticketServiceFallback() {
        log.warn("Ticket service fallback triggered");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Ticket service is temporarily unavailable, please try again later");
    }

    @RequestMapping("/payment-service")
    public ResponseEntity<String> paymentServiceFallback() {
        log.warn("Payment service fallback triggered");
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Payment service is temporarily unavailable, please try again later");
    }
}