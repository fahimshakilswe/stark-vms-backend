package com.stark.vms.service;

import com.stark.vms.dto.request.LoginRequest;
import com.stark.vms.dto.request.RegisterRequest;
import com.stark.vms.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
