package com.ecommerce.auth.application.mapper;

import com.ecommerce.auth.application.dto.request.RegisterUserRequest;
import com.ecommerce.auth.application.dto.response.AuthenticationResponse;
import com.ecommerce.auth.application.dto.response.UserProfileResponse;
import com.ecommerce.auth.application.port.GeneratedAccessToken;
import com.ecommerce.auth.domain.model.UserAccount;
import com.ecommerce.auth.domain.model.UserRole;
import org.springframework.stereotype.Component;

/**
 * Convierte entre entidades de dominio y objetos de transferencia (DTO).
 */
@Component
public class UserAccountMapper {

    private static final String BEARER_TOKEN_TYPE = "Bearer";

    public UserAccount toNewUserAccount(RegisterUserRequest registerUserRequest, String encodedPassword, UserRole assignedRole) {
        return UserAccount.builder()
                .username(registerUserRequest.username().trim())
                .email(registerUserRequest.email().trim().toLowerCase())
                .encodedPassword(encodedPassword)
                .role(assignedRole)
                .build();
    }

    public AuthenticationResponse toAuthenticationResponse(UserAccount userAccount, GeneratedAccessToken generatedAccessToken) {
        return new AuthenticationResponse(
                generatedAccessToken.tokenValue(),
                BEARER_TOKEN_TYPE,
                generatedAccessToken.expiresInSeconds(),
                userAccount.getUsername(),
                userAccount.getRole().name()
        );
    }

    public UserProfileResponse toUserProfileResponse(UserAccount userAccount) {
        return new UserProfileResponse(
                userAccount.getId(),
                userAccount.getUsername(),
                userAccount.getEmail(),
                userAccount.getRole().name(),
                userAccount.getCreatedAt()
        );
    }
}
