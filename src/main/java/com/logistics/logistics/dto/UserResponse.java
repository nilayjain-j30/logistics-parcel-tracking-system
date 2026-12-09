
package com.logistics.logistics.dto;

import java.time.LocalDateTime;

import com.logistics.logistics.model.User.Role;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponse {

    private Long id;

    private String name;

    private String email;

    private String mobile;

    private Role role;

    private boolean active;

    private LocalDateTime createdAt;
}
