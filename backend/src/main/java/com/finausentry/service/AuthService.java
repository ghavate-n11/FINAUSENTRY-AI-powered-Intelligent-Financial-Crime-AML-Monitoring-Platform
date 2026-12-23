package com.finausentry.service;

import com.finausentry.dto.AuthResponse;
import com.finausentry.dto.LoginRequest;
import com.finausentry.dto.RegisterRequest;
import com.finausentry.dto.UserDto;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    UserDto register(RegisterRequest request);
    UserDto getCurrentUser(String username);
}
