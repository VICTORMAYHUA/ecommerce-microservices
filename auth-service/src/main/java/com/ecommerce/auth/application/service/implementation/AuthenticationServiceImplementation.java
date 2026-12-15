package com.ecommerce.auth.application.service.implementation;

import com.ecommerce.auth.application.dto.request.LoginRequest;
import com.ecommerce.auth.application.dto.request.RegisterUserRequest;
import com.ecommerce.auth.application.dto.response.AuthenticationResponse;
import com.ecommerce.auth.application.mapper.UserAccountMapper;
import com.ecommerce.auth.application.port.AccessTokenGenerator;
import com.ecommerce.auth.application.port.GeneratedAccessToken;
import com.ecommerce.auth.application.service.AuthenticationService;
import com.ecommerce.auth.domain.exception.InvalidCredentialsException;
import com.ecommerce.auth.domain.exception.UserAlreadyExistsException;
import com.ecommerce.auth.domain.model.UserAccount;
import com.ecommerce.auth.domain.model.UserRole;
import com.ecommerce.auth.infrastructure.persistence.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImplementation implements AuthenticationService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenGenerator accessTokenGenerator;
    private final UserAccountMapper userAccountMapper;

    @Override
    @Transactional
    public AuthenticationResponse registerUser(RegisterUserRequest registerUserRequest) {
        ensureUsernameIsAvailable(registerUserRequest.username().trim());
        ensureEmailIsAvailable(registerUserRequest.email().trim().toLowerCase());

        String encodedPassword = passwordEncoder.encode(registerUserRequest.password());
        UserAccount newUserAccount = userAccountMapper.toNewUserAccount(registerUserRequest, encodedPassword, UserRole.USER);
        UserAccount savedUserAccount = userAccountRepository.save(newUserAccount);

        return buildAuthenticationResponse(savedUserAccount);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthenticationResponse login(LoginRequest loginRequest) {
        UserAccount existingUserAccount = userAccountRepository.findByUsername(loginRequest.username().trim())
                .orElseThrow(InvalidCredentialsException::new);

        boolean passwordMatches = passwordEncoder.matches(loginRequest.password(), existingUserAccount.getEncodedPassword());
        if (!passwordMatches || !existingUserAccount.isEnabled()) {
            throw new InvalidCredentialsException();
        }

        return buildAuthenticationResponse(existingUserAccount);
    }

    private AuthenticationResponse buildAuthenticationResponse(UserAccount userAccount) {
        GeneratedAccessToken generatedAccessToken = accessTokenGenerator.generateAccessToken(userAccount);
        return userAccountMapper.toAuthenticationResponse(userAccount, generatedAccessToken);
    }

    private void ensureUsernameIsAvailable(String username) {
        if (userAccountRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("El nombre de usuario ya está registrado: " + username);
        }
    }

    private void ensureEmailIsAvailable(String email) {
        if (userAccountRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("El correo ya está registrado: " + email);
        }
    }
}
