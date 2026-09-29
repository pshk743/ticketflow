package com.ticketflow.user.controller;

import com.ticketflow.user.dto.request.UpdateUserRequest;
import com.ticketflow.user.dto.response.UserListResponse;
import com.ticketflow.user.dto.response.UserResponse;
import com.ticketflow.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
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
            Authentication authentication) {
        log.info("Update request for user: {}", userId);
        if (authentication == null) {
            log.warn("No authentication provided");
            throw new IllegalArgumentException("Authentication required");
        }
        Long currentUserId = (Long) authentication.getPrincipal();
        if (!currentUserId.equals(userId)) {
            log.warn("User {} tried to update user {}", currentUserId, userId);
            throw new IllegalArgumentException("Forbidden");
        }
        log.info("User updated successfully: {}", userId);
        return userService.updateUser(userId, request);
    }

    @DeleteMapping("/{userId}")
    public void deleteUser(
            @PathVariable Long userId,
            Authentication authentication) {
        log.info("Delete request for user: {}", userId);
        if (authentication == null) {
            log.warn("No authentication provided");
            throw new IllegalArgumentException("Authentication required");
        }
        Long currentUserId = (Long) authentication.getPrincipal();
        if (!currentUserId.equals(userId)) {
            log.warn("User {} tried to delete user {}", currentUserId, userId);
            throw new IllegalArgumentException("Forbidden");
        }
        userService.deleteUser(userId);
        log.info("User deleted successfully: {}", userId);
    }
}
