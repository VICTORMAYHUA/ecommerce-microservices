package com.ecommerce.auth.application.service.implementation;

import com.ecommerce.auth.application.dto.request.LoginRequest;
import com.ecommerce.auth.application.dto.request.RegisterUserRequest;
import com.ecommerce.auth.application.dto.response.AuthenticationResponse;
import com.ecommerce.auth.application.mapper.UserAccountMapper;
import com.ecommerce.auth.application.port.AccessTokenGenerator;
import com.ecommerce.auth.application.port.GeneratedAccessToken;
import com.ecommerce.auth.domain.exception.InvalidCredentialsException;
import com.ecommerce.auth.domain.exception.UserAlreadyExistsException;
import com.ecommerce.auth.domain.model.UserAccount;
import com.ecommerce.auth.domain.model.UserRole;
import com.ecommerce.auth.infrastructure.persistence.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplementationTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccessTokenGenerator accessTokenGenerator;

    private AuthenticationServiceImplementation authenticationService;

    @BeforeEach
    void setUpAuthenticationService() {
        authenticationService = new AuthenticationServiceImplementation(
                userAccountRepository, passwordEncoder, accessTokenGenerator, new UserAccountMapper());
    }

    @Test
    void shouldRegisterNewUserWithUserRoleAndReturnToken() {
        RegisterUserRequest registerUserRequest = new RegisterUserRequest("maria.lopez", "Maria@Correo.com", "ClaveSegura123");
        when(userAccountRepository.existsByUsername("maria.lopez")).thenReturn(false);
        when(userAccountRepository.existsByEmail("maria@correo.com")).thenReturn(false);
        when(passwordEncoder.encode("ClaveSegura123")).thenReturn("hash-de-la-clave");
        when(userAccountRepository.save(any(UserAccount.class))).thenAnswer(saveInvocation -> saveInvocation.getArgument(0));
        when(accessTokenGenerator.generateAccessToken(any(UserAccount.class)))
                .thenReturn(new GeneratedAccessToken("token-generado", 3600));

        AuthenticationResponse authenticationResponse = authenticationService.registerUser(registerUserRequest);

        assertThat(authenticationResponse.accessToken()).isEqualTo("token-generado");
        assertThat(authenticationResponse.role()).isEqualTo(UserRole.USER.name());
        assertThat(authenticationResponse.tokenType()).isEqualTo("Bearer");
    }

    @Test
    void shouldRejectRegistrationWhenUsernameAlreadyExists() {
        RegisterUserRequest registerUserRequest = new RegisterUserRequest("maria.lopez", "maria@correo.com", "ClaveSegura123");
        when(userAccountRepository.existsByUsername("maria.lopez")).thenReturn(true);

        assertThatThrownBy(() -> authenticationService.registerUser(registerUserRequest))
                .isInstanceOf(UserAlreadyExistsException.class);
        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void shouldRejectLoginWhenPasswordDoesNotMatch() {
        UserAccount existingUserAccount = UserAccount.builder()
                .username("maria.lopez")
                .email("maria@correo.com")
                .encodedPassword("hash-de-la-clave")
                .role(UserRole.USER)
                .build();
        when(userAccountRepository.findByUsername("maria.lopez")).thenReturn(Optional.of(existingUserAccount));
        when(passwordEncoder.matches("ClaveIncorrecta", "hash-de-la-clave")).thenReturn(false);

        assertThatThrownBy(() -> authenticationService.login(new LoginRequest("maria.lopez", "ClaveIncorrecta")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectLoginWhenUserDoesNotExist() {
        when(userAccountRepository.findByUsername("usuario.inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authenticationService.login(new LoginRequest("usuario.inexistente", "CualquierClave")))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
