
package com.logistics.logistics.service;

import java.util.List;

import com.logistics.logistics.dto.UserRequest;
import com.logistics.logistics.dto.UserResponse;
import com.logistics.logistics.dto.UpdateUserRoleRequest;

public interface UserService {

    UserResponse createUser(UserRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, UserRequest request);

    void deactivateUser(Long id);

    UserResponse updateUserRole(Long id, UpdateUserRoleRequest request);
}