package com.insanebiz.platform.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * Utility class for password generation, hashing, and verification.
 * Uses BCrypt with strength 12 for secure password hashing.
 */
@Component
@Slf4j
public class PasswordUtil {

    private static final int BCRYPT_STRENGTH = 12;
    private static final int TEMP_PASSWORD_LENGTH = 12;
    private static final String PASSWORD_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";

    private final BCryptPasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom;

    public PasswordUtil() {
        this.passwordEncoder = new BCryptPasswordEncoder(BCRYPT_STRENGTH);
        this.secureRandom = new SecureRandom();
    }

    /**
     * Generates a random temporary password.
     * Password contains uppercase, lowercase, digits, and special characters.
     *
     * @return A random 12-character password
     */
    public String generateTemporaryPassword() {
        StringBuilder password = new StringBuilder(TEMP_PASSWORD_LENGTH);
        
        for (int i = 0; i < TEMP_PASSWORD_LENGTH; i++) {
            int randomIndex = secureRandom.nextInt(PASSWORD_CHARS.length());
            password.append(PASSWORD_CHARS.charAt(randomIndex));
        }
        
        String generatedPassword = password.toString();
        log.debug("Generated temporary password of length: {}", TEMP_PASSWORD_LENGTH);
        return generatedPassword;
    }

    /**
     * Hashes a plain text password using BCrypt with strength 12.
     *
     * @param plainPassword The plain text password
     * @return BCrypt hashed password
     */
    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        String hashedPassword = passwordEncoder.encode(plainPassword);
        log.debug("Password hashed successfully");
        return hashedPassword;
    }

    /**
     * Verifies a plain text password against a BCrypt hash.
     *
     * @param plainPassword  The plain text password to verify
     * @param hashedPassword The BCrypt hashed password
     * @return true if password matches, false otherwise
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            log.warn("Password verification failed: null input");
            return false;
        }
        
        boolean matches = passwordEncoder.matches(plainPassword, hashedPassword);
        log.debug("Password verification result: {}", matches);
        return matches;
    }
}
