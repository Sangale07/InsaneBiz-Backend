package com.insanebiz.platform.controller;

import com.insanebiz.platform.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Temporary controller to generate password hashes for testing.
 * DELETE THIS IN PRODUCTION!
 */
@RestController
@RequestMapping("/api/v1/public/hash")
@RequiredArgsConstructor
public class PasswordHashController {

    private final PasswordUtil passwordUtil;

    /**
     * Generate a BCrypt hash for a given password.
     * This is a PUBLIC endpoint for testing only.
     * 
     * @param password The plain text password
     * @return The BCrypt hash
     */
    @GetMapping
    public Map<String, String> generateHash(@RequestParam String password) {
        String hash = passwordUtil.hashPassword(password);
        
        Map<String, String> response = new HashMap<>();
        response.put("password", password);
        response.put("hash", hash);
        response.put("sql", "INSERT INTO users (tenant_id, employee_id, username, password_hash, user_type, status, created_at, updated_at) VALUES (NULL, NULL, 'admin@test.com', '" + hash + "', 'SUPER_ADMIN', 'ACTIVE', NOW(), NOW());");
        
        return response;
    }
}
