package com.ticketflow.user.mapper;

import com.ticketflow.user.dto.response.JwtTokenPairResponse;
import com.ticketflow.user.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtTokenMapper {
    
    private final JwtUtil jwtUtil;

    public JwtTokenPairResponse toJwtTokenPairResponse(Long userId, String username, String email) {
        return jwtUtil.generateTokenPair(userId, username, email);
    }

    public JwtTokenPairResponse toJwtTokenPairResponse(Long userId, String username) {
        return jwtUtil.generateTokenPair(userId, username, "");
    }
}
