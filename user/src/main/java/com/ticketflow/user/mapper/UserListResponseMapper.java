package com.ticketflow.user.mapper;

import com.ticketflow.user.dto.response.UserListResponse;
import com.ticketflow.user.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserListResponseMapper {

    public UserListResponse toUserListResponse(UserEntity entity) {
        return new UserListResponse(
                entity.getId(),
                entity.getUsername(),
                entity.getEmail(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
