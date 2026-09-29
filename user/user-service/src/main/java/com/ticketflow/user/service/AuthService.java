package com.ticketflow.user.service;

import com.ticketflow.user.dto.request.LoginRequest;
import com.ticketflow.user.dto.request.RegisterRequest;
import com.ticketflow.user.dto.response.LoginResponse;
import com.ticketflow.user.dto.response.RegisterResponse;
import com.ticketflow.user.dto.response.JwtTokenPairResponse;
import com.ticketflow.user.entity.UserEntity;
import com.ticketflow.user.factory.UserFactory;
import com.ticketflow.user.mapper.RegisterResponseMapper;
import com.ticketflow.user.mapper.LoginResponseMapper;
import com.ticketflow.user.mapper.JwtTokenMapper;
import com.ticketflow.user.repository.UserRepository;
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
    
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (userRepository.findByUsername(request.username()).isPresent()) {
            log.warn("Username already exists: {}", request.username());
            throw new IllegalArgumentException("Username already registered");
        }
        
        if (userRepository.findByEmail(request.email()).isPresent()) {
            log.warn("Email already exists: {}", request.email());
            throw new IllegalArgumentException("Email already registered");
        }
        
        UserEntity user = userFactory.createUser(request);
        UserEntity saved = userRepository.save(user);
        log.info("User registered: {}", request.username());
        return registerResponseMapper.toRegisterResponse(saved);
    }
    
    @Transactional
    public LoginResponse authenticate(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> {
                log.warn("User not found by email: {}", request.email());
                return new IllegalArgumentException("User not found");
            });
        
        log.info("User found: {}, checking password...", request.email());
        boolean passwordMatch = passwordEncoder.matches(request.password(), user.getPasswordHash());
        log.info("Password match result: {}", passwordMatch);
        
        if (!passwordMatch) {
            log.warn("Invalid password for user: {}", request.email());
            throw new IllegalArgumentException("Invalid password");
        }
        
        log.info("User authenticated: {}", request.email());
        JwtTokenPairResponse tokenPair = jwtTokenMapper.toTokenPair(user.getId(), user.getUsername(), user.getEmail());
        return loginResponseMapper.toLoginResponse(tokenPair, user);
    }
}
