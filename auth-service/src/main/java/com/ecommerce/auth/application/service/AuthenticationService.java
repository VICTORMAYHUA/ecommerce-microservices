package com.ecommerce.auth.application.service;

import com.ecommerce.auth.application.dto.request.LoginRequest;
import com.ecommerce.auth.application.dto.request.RegisterUserRequest;
import com.ecommerce.auth.application.dto.response.AuthenticationResponse;

public interface AuthenticationService {

    AuthenticationResponse registerUser(RegisterUserRequest registerUserRequest);

    AuthenticationResponse login(LoginRequest loginRequest);
}
