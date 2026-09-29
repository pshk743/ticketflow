package com.ticketflow.user.mapper;

import com.ticketflow.user.dto.response.UserResponse;
import com.ticketflow.user.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserResponseMapper {

    public UserResponse toUserResponse(UserEntity entity) {
        return new UserResponse(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail()
        );
    }
}
