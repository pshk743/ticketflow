package com.ticketflow.user.mapper;

import com.ticketflow.user.dto.response.RegisterResponse;
import com.ticketflow.user.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class RegisterResponseMapper {

    public RegisterResponse toRegisterResponse(UserEntity entity) {
        return new RegisterResponse(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail()
        );
    }
}
