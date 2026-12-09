package com.logistics.logistics.dto;

import com.logistics.logistics.model.User.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private String message;
    private String token;
}