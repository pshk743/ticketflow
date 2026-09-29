package com.ticketflow.user.service;

import com.ticketflow.user.dto.request.UpdateUserRequest;
import com.ticketflow.user.dto.response.UserResponse;
import com.ticketflow.user.dto.response.UserListResponse;
import com.ticketflow.user.entity.UserEntity;
import com.ticketflow.user.mapper.UserResponseMapper;
import com.ticketflow.user.mapper.UserListResponseMapper;
import com.ticketflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final UserResponseMapper userResponseMapper;
    private final UserListResponseMapper userListResponseMapper;
    
    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        UserEntity user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.warn("User not found: {}", userId);
                return new IllegalArgumentException("User not found");
            });

        if (request.username() != null && !request.username().equals(user.getUsername())) {
            if (userRepository.findByUsername(request.username()).isPresent()) {
                log.warn("Username already exists: {}", request.username());
                throw new IllegalArgumentException("Username already registered");
            }
            user.setUsername(request.username());
        }

        if (request.email() != null && !request.email().equals(user.getEmail())) {
            if (userRepository.findByEmail(request.email()).isPresent()) {
                log.warn("Email already exists: {}", request.email());
                throw new IllegalArgumentException("Email already registered");
            }
            user.setEmail(request.email());
        }

        UserEntity updated = userRepository.save(user);
        log.info("User updated: {}", userId);
        return userResponseMapper.toUserResponse(updated);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        UserEntity user = userRepository.findById(userId)
            .orElseThrow(() -> {
                log.warn("User not found: {}", userId);
                return new IllegalArgumentException("User not found");
            });
        return userResponseMapper.toUserResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserListResponse> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll().stream()
                .map(userListResponseMapper::toUserListResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteUser(Long userId) {
        log.warn("User not found: {}", userId);
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found");
        }
        userRepository.deleteById(userId);
        log.info("User deleted: {}", userId);
    }
}
