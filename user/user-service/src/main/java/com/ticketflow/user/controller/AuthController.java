package com.ticketflow.user.controller;

import com.ticketflow.user.dto.request.LoginRequest;
import com.ticketflow.user.dto.request.RefreshTokenRequest;
import com.ticketflow.user.dto.request.RegisterRequest;
import com.ticketflow.user.dto.response.LoginResponse;
import com.ticketflow.user.dto.response.RegisterResponse;
import com.ticketflow.user.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@RequestBody RegisterRequest request) {
        log.info("Register request for username: {}", request.username());
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        log.info("Login request for email: {}", request.email());
        return authService.authenticate(request);
    }

    @PostMapping("/refresh")
    public LoginResponse refresh(@RequestBody RefreshTokenRequest request) {
        log.info("Refresh token request");
        return authService.refresh(request.refreshToken());
    }
}
