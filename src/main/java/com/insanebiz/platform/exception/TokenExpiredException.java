package com.insanebiz.platform.exception;

/**
 * Exception thrown when a JWT token has expired.
 */
public class TokenExpiredException extends AuthenticationException {
    
    public TokenExpiredException() {
        super("TOKEN_EXPIRED", "Authentication token has expired");
    }
    
    public TokenExpiredException(String message) {
        super("TOKEN_EXPIRED", message);
    }
}
