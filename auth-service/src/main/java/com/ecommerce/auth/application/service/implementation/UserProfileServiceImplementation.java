package com.ecommerce.auth.application.service.implementation;

import com.ecommerce.auth.application.dto.response.UserProfileResponse;
import com.ecommerce.auth.application.mapper.UserAccountMapper;
import com.ecommerce.auth.application.service.UserProfileService;
import com.ecommerce.auth.domain.exception.UserAccountNotFoundException;
import com.ecommerce.auth.infrastructure.persistence.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserProfileServiceImplementation implements UserProfileService {

    private final UserAccountRepository userAccountRepository;
    private final UserAccountMapper userAccountMapper;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse findProfileByUsername(String username) {
        return userAccountRepository.findByUsername(username)
                .map(userAccountMapper::toUserProfileResponse)
                .orElseThrow(() -> new UserAccountNotFoundException(username));
    }
}
