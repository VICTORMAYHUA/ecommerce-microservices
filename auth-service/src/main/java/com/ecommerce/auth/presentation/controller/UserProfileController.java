package com.ecommerce.auth.presentation.controller;

import com.ecommerce.auth.application.dto.response.UserProfileResponse;
import com.ecommerce.auth.application.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> findAuthenticatedUserProfile(Authentication authentication) {
        return ResponseEntity.ok(userProfileService.findProfileByUsername(authentication.getName()));
    }
}
