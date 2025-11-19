package com.insanebiz.platform.controller;

import com.insanebiz.platform.dto.request.ChangePasswordRequest;
import com.insanebiz.platform.dto.request.LoginRequest;
import com.insanebiz.platform.dto.request.SignUpRequest;
import com.insanebiz.platform.dto.response.LoginResponse;
import com.insanebiz.platform.dto.response.SignUpResponse;
import com.insanebiz.platform.security.CustomUserDetails;
import com.insanebiz.platform.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller for login, sign-up, and password management.
 * Handles user authentication, registration, and session management.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * User login endpoint.
     * Validates credentials and returns JWT token.
     *
     * @param request The login request with username and password
     * @return 200 OK with login response containing JWT token
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Tenant enquiry submission endpoint (Stage 1).
     * Creates an enquiry record that will be reviewed by sales/admin team.
     *
     * @param request The sign-up request with company and contact details
     * @return 201 CREATED with enquiry confirmation
     */
    @PostMapping("/signup")
    public ResponseEntity<SignUpResponse> signUp(@Valid @RequestBody SignUpRequest request) {
        SignUpResponse response = authService.signUp(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Change password endpoint.
     * Requires authentication. Validates old password before updating.
     *
     * @param authentication The authentication object containing user ID
     * @param request        The change password request
     * @return 200 OK on successful password change
     */
    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            org.springframework.security.core.Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        Integer userId = (Integer) authentication.getPrincipal();
        authService.changePassword(userId, request);
        return ResponseEntity.ok().build();
    }
}
