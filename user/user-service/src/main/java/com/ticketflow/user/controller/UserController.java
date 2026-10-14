package com.ticketflow.user.controller;

import com.ticketflow.user.dto.request.UpdateUserRequest;
import com.ticketflow.user.dto.response.UserListResponse;
import com.ticketflow.user.dto.response.UserResponse;
import com.ticketflow.user.exception.ForbiddenAccessException;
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

        assertCanModifyUser(userId, currentUserId, "update");
        return userService.updateUser(userId, request);
    }

    @DeleteMapping("/{userId}")
    public void deleteUser(
            @PathVariable Long userId,
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {

        assertCanModifyUser(userId, currentUserId, "delete");
        userService.deleteUser(userId);
        log.info("User deleted successfully: {}", userId);
    }

    private void assertCanModifyUser(Long targetUserId, Long currentUserId, String action) {
        if (currentUserId == null) {
            log.info("Service-to-service request: {} user {}", action, targetUserId);
            return;
        }
        if (!currentUserId.equals(targetUserId)) {
            log.warn("User {} tried to {} user {}", currentUserId, action, targetUserId);
            throw new ForbiddenAccessException("You can only " + action + " your own account");
        }
        log.info("Gateway request: {} user {} by owner {}", action, targetUserId, currentUserId);
    }
}
