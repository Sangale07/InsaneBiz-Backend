package com.insanebiz.platform.security;

import com.insanebiz.platform.entity.User;
import com.insanebiz.platform.entity.UserStatus;
import com.insanebiz.platform.entity.UserType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * Custom UserDetails implementation wrapping User entity.
 * Provides Spring Security with user authentication and authorization details.
 */
public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    public Integer getId() {
        return user.getId();
    }

    public Integer getTenantId() {
        return user.getTenantId();
    }

    public Long getEmployeeId() {
        return user.getEmployeeId();
    }

    public UserType getUserType() {
        return user.getUserType();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Return user type as granted authority with ROLE_ prefix
        String role = "ROLE_" + user.getUserType().name();
        return Collections.singletonList(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return user.getStatus() != UserStatus.LOCKED;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.getStatus() == UserStatus.ACTIVE;
    }
}
