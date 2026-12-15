package com.ecommerce.auth.infrastructure.configuration;

import com.ecommerce.auth.domain.model.UserAccount;
import com.ecommerce.auth.domain.model.UserRole;
import com.ecommerce.auth.infrastructure.persistence.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea la cuenta de administrador al iniciar, solo si está configurada y aún no existe.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdministratorAccountInitializer implements ApplicationRunner {

    private final AdministratorAccountProperties administratorAccountProperties;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments applicationArguments) {
        String administratorPassword = administratorAccountProperties.password();
        if (administratorPassword == null || administratorPassword.isBlank()) {
            log.info("No se configuró un administrador inicial (ADMIN_PASSWORD vacío)");
            return;
        }
        if (userAccountRepository.existsByUsername(administratorAccountProperties.username())) {
            return;
        }

        UserAccount administratorAccount = UserAccount.builder()
                .username(administratorAccountProperties.username())
                .email(administratorAccountProperties.email())
                .encodedPassword(passwordEncoder.encode(administratorPassword))
                .role(UserRole.ADMIN)
                .build();
        userAccountRepository.save(administratorAccount);
        log.info("Administrador inicial creado: {}", administratorAccountProperties.username());
    }
}
