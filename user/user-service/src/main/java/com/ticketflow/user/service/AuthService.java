package com.ticketflow.user.service;

import com.ticketflow.user.dto.request.LoginRequest;
import com.ticketflow.user.dto.request.RegisterRequest;
import com.ticketflow.user.dto.response.LoginResponse;
import com.ticketflow.user.dto.response.RegisterResponse;
import com.ticketflow.user.dto.response.JwtTokenPairResponse;
import com.ticketflow.user.entity.UserEntity;
import com.ticketflow.user.exception.UserAlreadyExistsException;
import com.ticketflow.user.exception.InvalidCredentialsException;
import com.ticketflow.user.factory.UserFactory;
import com.ticketflow.user.mapper.RegisterResponseMapper;
import com.ticketflow.user.mapper.LoginResponseMapper;
import com.ticketflow.user.mapper.JwtTokenMapper;
import com.ticketflow.user.repository.UserRepository;
import com.ticketflow.user.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserFactory userFactory;
    private final RegisterResponseMapper registerResponseMapper;
    private final LoginResponseMapper loginResponseMapper;
    private final JwtTokenMapper jwtTokenMapper;
    private final JwtUtil jwtUtil;
    
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            log.warn("Registration failed: username already exists - {}", request.username());
            throw new UserAlreadyExistsException("Username already registered");
        }
        
        if (userRepository.findByEmail(request.email()).isPresent()) {
            log.warn("Registration failed: email already exists - {}", request.email());
            throw new UserAlreadyExistsException("Email already registered");
        }
        
        UserEntity user = userFactory.createUser(request);
        UserEntity saved = userRepository.save(user);
        log.info("User registered successfully: {}", request.username());
        return registerResponseMapper.toRegisterResponse(saved);
    }
    
    @Transactional
    public LoginResponse authenticate(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> {
                log.warn("Login failed: user not found - {}", request.email());
                return new InvalidCredentialsException("Invalid email or password");
            });
        
        boolean passwordMatch = passwordEncoder.matches(request.password(), user.getPasswordHash());
        
        if (!passwordMatch) {
            log.warn("Login failed: invalid password - {}", request.email());
            throw new InvalidCredentialsException("Invalid email or password");
        }
        
        log.info("User logged in: {}", request.email());
        JwtTokenPairResponse tokenPair = jwtTokenMapper.toJwtTokenPairResponse(user.getId(), user.getUsername(), user.getEmail());
        return loginResponseMapper.toLoginResponse(tokenPair, user);
    }

    @Transactional(readOnly = true)
    public LoginResponse refresh(String refreshToken) {
        Long userId = jwtUtil.getUserIdFromRefreshToken(refreshToken);
        UserEntity user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.warn("Refresh failed: user not found - {}", userId);
                return new InvalidCredentialsException("Invalid or expired refresh token");
            });

        log.info("Tokens refreshed for user: {}", user.getEmail());
        JwtTokenPairResponse tokenPair = jwtTokenMapper.toJwtTokenPairResponse(
                user.getId(), user.getUsername(), user.getEmail());
        return loginResponseMapper.toLoginResponse(tokenPair, user);
    }
}


