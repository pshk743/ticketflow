package com.ticketflow.user.mapper;

import com.ticketflow.user.dto.response.LoginResponse;
import com.ticketflow.user.dto.response.JwtTokenPairResponse;
import com.ticketflow.user.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class LoginResponseMapper {

    public LoginResponse toLoginResponse(JwtTokenPairResponse tokenPair, UserEntity entity) {
        return new LoginResponse(
                tokenPair.accessToken(),
                tokenPair.refreshToken(),
                entity.getId(),
                entity.getUsername()
        );
    }
}
