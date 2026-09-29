package com.ticketflow.user.factory;

import com.ticketflow.user.dto.request.RegisterRequest;
import com.ticketflow.user.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserFactory {
    
    private final PasswordEncoder passwordEncoder;
    
    public UserEntity createUser(RegisterRequest request) {
        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        return user;
    }
}
