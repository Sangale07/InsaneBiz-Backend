package com.insanebiz.platform.service;

import com.insanebiz.platform.dto.request.ChangePasswordRequest;
import com.insanebiz.platform.dto.request.LoginRequest;
import com.insanebiz.platform.dto.request.SignUpRequest;
import com.insanebiz.platform.dto.response.LoginResponse;
import com.insanebiz.platform.dto.response.SignUpResponse;
import com.insanebiz.platform.entity.*;
import com.insanebiz.platform.exception.AuthenticationException;
import com.insanebiz.platform.exception.BusinessException;
import com.insanebiz.platform.exception.InvalidCredentialsException;
import com.insanebiz.platform.exception.ResourceNotFoundException;
import com.insanebiz.platform.repository.*;
import com.insanebiz.platform.security.JwtTokenProvider;
import com.insanebiz.platform.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Implementation of AuthService for authentication operations.
 * Handles user login with credential validation, JWT token generation,
 * and password change functionality.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final TenantEnquiryRepository tenantEnquiryRepository;
    private final PasswordUtil passwordUtil;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Authenticate user with credentials and generate JWT token.
     * 
     * Requirements: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6
     * 
     * @param request Login request with username and password
     * @return Login response with JWT token and user details
     * @throws InvalidCredentialsException if credentials are invalid
     * @throws AuthenticationException if user is inactive
     */
    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for username: {}", request.getUsername());

        // Requirement 3.1: Validate that the email exists in the users table
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    log.warn("Login failed: User not found for username: {}", request.getUsername());
                    return new InvalidCredentialsException();
                });

        // Requirement 3.2: Verify the password hash using BCrypt comparison
        boolean passwordMatches = passwordUtil.verifyPassword(request.getPassword(), user.getPasswordHash());
        if (!passwordMatches) {
            log.warn("Login failed: Invalid password for username: {}", request.getUsername());
            // Requirement 3.5: Return error without revealing whether email or password was incorrect
            throw new InvalidCredentialsException();
        }

        // Requirement 3.6: Reject login attempts for users with status set to "Inactive"
        if (user.getStatus() != UserStatus.ACTIVE) {
            log.warn("Login failed: User account is not active. Status: {}, Username: {}", 
                    user.getStatus(), request.getUsername());
            throw new AuthenticationException("ACCOUNT_INACTIVE", 
                    "User account is not active. Please contact administrator.");
        }

        // Requirement 3.4: Update the last login timestamp for the user
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        log.info("Updated last login timestamp for user: {}", user.getId());

        // Requirement 3.3: Generate a JWT token with user ID, tenant ID, and user type as claims
        String token = jwtTokenProvider.generateToken(
                user.getId(),
                user.getTenantId(),
                user.getUserType()
        );

        log.info("Login successful for user: {}, userType: {}, tenantId: {}", 
                user.getId(), user.getUserType(), user.getTenantId());

        return new LoginResponse(
                token,
                user.getUserType(),
                user.getTenantId(),
                user.getEmployeeId()
        );
    }

    /**
     * Submit a tenant enquiry (Stage 1 of onboarding).
     * Creates an enquiry record that will be reviewed and converted by SuperAdmin.
     *
     * @param request Sign-up request with company and contact details
     * @return Sign-up response with enquiry ID and confirmation message
     * @throws BusinessException if validation fails
     */
    @Override
    @Transactional
    public SignUpResponse signUp(SignUpRequest request) {
        log.info("Tenant enquiry submission for company: {}, email: {}", 
                request.getCompanyName(), request.getEmail());

        // Check if email already has an enquiry
        tenantEnquiryRepository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    if ("New".equals(existing.getStatus()) || "Contacted".equals(existing.getStatus())) {
                        log.warn("Enquiry already exists for email: {}", request.getEmail());
                        throw new BusinessException("ENQUIRY_EXISTS", 
                                "An enquiry already exists for this email. Our team will contact you soon.");
                    }
                });

        // Create tenant enquiry
        TenantEnquiry enquiry = new TenantEnquiry();
        enquiry.setCompanyName(request.getCompanyName());
        enquiry.setContactPerson(request.getContactPerson());
        enquiry.setEmail(request.getEmail());
        enquiry.setPhone(request.getPhone());
        enquiry.setIndustry(request.getIndustry());
        enquiry.setCountry(request.getCountry());
        enquiry.setState(request.getState());
        enquiry.setCity(request.getCity());
        enquiry.setMessage(request.getMessage());
        enquiry.setSource(request.getSource() != null ? request.getSource() : "Website");
        enquiry.setStatus("New");

        TenantEnquiry savedEnquiry = tenantEnquiryRepository.save(enquiry);
        log.info("Tenant enquiry created with ID: {} for company: {}", 
                savedEnquiry.getId(), request.getCompanyName());

        // TODO: Send notification to sales team
        // TODO: Send confirmation email to enquirer

        return new SignUpResponse(savedEnquiry.getId());
    }

    /**
     * Change user password after verifying old password.
     * 
     * Requirements: 3.2, 3.5
     * 
     * @param userId  User ID
     * @param request Change password request with old and new passwords
     * @throws InvalidCredentialsException if old password is incorrect
     * @throws ResourceNotFoundException if user not found
     */
    @Override
    @Transactional
    public void changePassword(Integer userId, ChangePasswordRequest request) {
        log.info("Password change request for user: {}", userId);

        // Find user by ID
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Password change failed: User not found with ID: {}", userId);
                    return new ResourceNotFoundException("User not found with ID: " + userId);
                });

        // Requirement 3.2: Verify old password using BCrypt comparison
        boolean oldPasswordMatches = passwordUtil.verifyPassword(
                request.getOldPassword(), 
                user.getPasswordHash()
        );
        
        if (!oldPasswordMatches) {
            log.warn("Password change failed: Old password incorrect for user: {}", userId);
            throw new InvalidCredentialsException("Old password is incorrect");
        }

        // Hash new password and update
        String newPasswordHash = passwordUtil.hashPassword(request.getNewPassword());
        user.setPasswordHash(newPasswordHash);
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", userId);
    }
}
