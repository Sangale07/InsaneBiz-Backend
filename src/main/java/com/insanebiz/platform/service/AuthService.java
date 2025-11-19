package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.ChangePasswordRequest;
import com.insanebiz.platform.dto.request.LoginRequest;
import com.insanebiz.platform.dto.request.SignUpRequest;
import com.insanebiz.platform.dto.response.LoginResponse;
import com.insanebiz.platform.dto.response.SignUpResponse;

/**
 * Service interface for authentication operations.
 * Handles user login, sign-up, password management, and session management.
 */
public interface AuthService {

    /**
     * Authenticate user with credentials and generate JWT token.
     *
     * @param request Login request with username and password
     * @return Login response with JWT token and user details
     * @throws com.insanebiz.platform.exception.InvalidCredentialsException if credentials are invalid
     * @throws com.insanebiz.platform.exception.AuthenticationException if user is inactive
     */
    LoginResponse login(LoginRequest request);

    /**
     * Submit a tenant enquiry (Stage 1 of onboarding).
     * Creates an enquiry record that will be reviewed and converted by SuperAdmin.
     *
     * @param request Sign-up request with company and contact details
     * @return Sign-up response with enquiry ID and confirmation message
     * @throws com.insanebiz.platform.exception.BusinessException if validation fails
     */
    SignUpResponse signUp(SignUpRequest request);

    /**
     * Change user password after verifying old password.
     *
     * @param userId  User ID
     * @param request Change password request with old and new passwords
     * @throws com.insanebiz.platform.exception.InvalidCredentialsException if old password is incorrect
     * @throws com.insanebiz.platform.exception.ResourceNotFoundException if user not found
     */
    void changePassword(Integer userId, ChangePasswordRequest request);
}
