package com.ecommerce.auth.application.service;

import com.ecommerce.auth.application.dto.response.UserProfileResponse;

public interface UserProfileService {

    UserProfileResponse findProfileByUsername(String username);
}
