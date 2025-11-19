package com.insanebiz.platform.security;

import com.insanebiz.platform.entity.UserType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT token provider for generating and validating JWT tokens.
 * Tokens contain userId, tenantId, and userType as claims.
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expirationMs) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Generate JWT token with user claims.
     *
     * @param userId   User ID
     * @param tenantId Tenant ID (can be null for SuperAdmin)
     * @param userType User type
     * @return JWT token string
     */
    public String generateToken(Integer userId, Integer tenantId, UserType userType) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("userId", userId)
                .claim("tenantId", tenantId)
                .claim("userType", userType.name())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Validate JWT token and return claims.
     *
     * @param token JWT token
     * @return Claims if valid
     * @throws io.jsonwebtoken.JwtException if token is invalid or expired
     */
    public Claims validateToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extract user ID from token.
     *
     * @param token JWT token
     * @return User ID
     */
    public Integer getUserIdFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.get("userId", Integer.class);
    }

    /**
     * Extract tenant ID from token.
     *
     * @param token JWT token
     * @return Tenant ID (can be null for SuperAdmin)
     */
    public Integer getTenantIdFromToken(String token) {
        Claims claims = validateToken(token);
        return claims.get("tenantId", Integer.class);
    }

    /**
     * Extract user type from token.
     *
     * @param token JWT token
     * @return User type
     */
    public UserType getUserTypeFromToken(String token) {
        Claims claims = validateToken(token);
        String userTypeStr = claims.get("userType", String.class);
        return UserType.valueOf(userTypeStr);
    }
}
