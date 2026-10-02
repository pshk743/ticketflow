package com.ticketflow.user.controller;

import com.ticketflow.user.dto.request.UpdateUserRequest;
import com.ticketflow.user.dto.response.UserListResponse;
import com.ticketflow.user.dto.response.UserResponse;
import com.ticketflow.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{userId}")
    public UserResponse getUserById(@PathVariable Long userId) {
        log.info("Getting user by ID: {}", userId);
        return userService.getUserById(userId);
    }

    @GetMapping
    public List<UserListResponse> getAllUsers() {
        log.info("Getting all users");
        return userService.getAllUsers();
    }

    @PatchMapping("/{userId}")
    public UserResponse updateUser(
            @PathVariable Long userId,
            @RequestBody UpdateUserRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {

        if (currentUserId != null) {
            log.info("Gateway request: Update user {} by user {}", userId, currentUserId);
            if (!currentUserId.equals(userId)) {
                log.warn("User {} tried to update user {}", currentUserId, userId);
                throw new SecurityException("Forbidden access");
            }
        } else {
            log.info("Service-to-service request: Update user {}", userId);
        }
        
        log.info("User updated successfully: {}", userId);
        return userService.updateUser(userId, request);
    }

    @DeleteMapping("/{userId}")
    public void deleteUser(
            @PathVariable Long userId,
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {

        if (currentUserId != null) {
            log.info("Gateway request: Delete user {} by user {}", userId, currentUserId);
            if (!currentUserId.equals(userId)) {
                log.warn("User {} tried to delete user {}", currentUserId, userId);
                throw new SecurityException("Forbidden access");
            }
        } else {
            log.info("Service-to-service request: Delete user {}", userId);
        }
        
        userService.deleteUser(userId);
        log.info("User deleted successfully: {}", userId);
    }
}
