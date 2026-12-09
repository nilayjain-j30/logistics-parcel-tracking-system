package com.logistics.logistics.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.logistics.logistics.dto.CustomerRegistrationRequest;
import com.logistics.logistics.dto.UserRequest;
import com.logistics.logistics.dto.UserResponse;
import com.logistics.logistics.model.User.Role;
import com.logistics.logistics.service.UserService;
import com.logistics.logistics.dto.LoginRequest;
import com.logistics.logistics.dto.LoginResponse;
import com.logistics.logistics.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerCustomer(
            @Valid @RequestBody CustomerRegistrationRequest request) {

        UserRequest userRequest = new UserRequest();

        userRequest.setName(request.getName());
        userRequest.setEmail(request.getEmail());
        userRequest.setMobile(request.getMobile());
        userRequest.setPassword(request.getPassword());
        userRequest.setRole(Role.CUSTOMER);

        UserResponse response = userService.createUser(userRequest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}