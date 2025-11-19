package com.insanebiz.platform.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility to generate BCrypt password hashes for manual user creation.
 * Run this class to generate hashes for passwords.
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(10);
        
        // Generate hashes for common passwords
        System.out.println("=== Password Hash Generator ===\n");
        
        String[] passwords = {
            "Admin123!",
            "Password123!",
            "SuperAdmin123!",
            "Test123!"
        };
        
        for (String password : passwords) {
            String hash = encoder.encode(password);
            System.out.println("Password: " + password);
            System.out.println("Hash:     " + hash);
            System.out.println();
        }
        
        // You can add your custom password here
        System.out.println("=== Custom Password ===");
        String customPassword = "YourPasswordHere";
        String customHash = encoder.encode(customPassword);
        System.out.println("Password: " + customPassword);
        System.out.println("Hash:     " + customHash);
    }
}
