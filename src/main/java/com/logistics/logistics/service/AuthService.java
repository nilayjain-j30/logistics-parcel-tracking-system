package com.logistics.logistics.service;

import com.logistics.logistics.dto.LoginRequest;
import com.logistics.logistics.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}