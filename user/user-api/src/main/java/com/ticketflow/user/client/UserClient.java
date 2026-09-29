package com.ticketflow.user.client;

import com.ticketflow.user.dto.request.LoginRequest;
import com.ticketflow.user.dto.request.RegisterRequest;
import com.ticketflow.user.dto.request.UpdateUserRequest;
import com.ticketflow.user.dto.response.JwtTokenPairResponse;
import com.ticketflow.user.dto.response.LoginResponse;
import com.ticketflow.user.dto.response.RegisterResponse;
import com.ticketflow.user.dto.response.UserListResponse;
import com.ticketflow.user.dto.response.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "user-service", url = "${user-service.url}")
public interface UserClient {

    @PostMapping("/api/auth/register")
    RegisterResponse register(@RequestBody RegisterRequest request);

    @PostMapping("/api/auth/login")
    LoginResponse login(@RequestBody LoginRequest request);

    @GetMapping("/api/users/{id}")
    UserResponse getUserById(@PathVariable Long id);

    @GetMapping("/api/users")
    List<UserListResponse> getAllUsers();

    @PutMapping("/api/users/{id}")
    UserResponse updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest request);

    @PostMapping("/api/users/refresh")
    JwtTokenPairResponse refreshToken(@RequestHeader String refreshToken);
}
