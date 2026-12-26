package com.recruitcrm.candidate.service;

import com.recruitcrm.candidate.dto.request.LoginRequest;
import com.recruitcrm.candidate.dto.request.RegisterRequest;
import com.recruitcrm.candidate.dto.response.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
