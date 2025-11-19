package com.insanebiz.platform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Configuration class to enable JPA auditing.
 * Automatically populates createdBy and updatedBy fields based on the current authenticated user.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<Integer> auditorProvider() {
        return new AuditorAwareImpl();
    }

    /**
     * Implementation of AuditorAware to provide the current user ID for audit fields.
     */
    static class AuditorAwareImpl implements AuditorAware<Integer> {
        @Override
        public Optional<Integer> getCurrentAuditor() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated() 
                || "anonymousUser".equals(authentication.getPrincipal())) {
                return Optional.empty();
            }
            
            // Extract user ID from authentication principal
            // This will be implemented properly when we have UserDetails implementation
            try {
                return Optional.of(Integer.parseInt(authentication.getName()));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
    }
}
