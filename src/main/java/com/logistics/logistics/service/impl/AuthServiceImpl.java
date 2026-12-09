package com.logistics.logistics.service.impl;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.logistics.logistics.dto.LoginRequest;
import com.logistics.logistics.dto.LoginResponse;
import com.logistics.logistics.model.User;
import com.logistics.logistics.repository.UserRepository;
import com.logistics.logistics.service.AuthService;
import com.logistics.logistics.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid email or password"
                        )
                );


        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "Your account is inactive. Please contact administrator."
            );
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        return LoginResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .message("Login successful")
                .token(jwtService.generateToken(user))
                .build();
    }
}