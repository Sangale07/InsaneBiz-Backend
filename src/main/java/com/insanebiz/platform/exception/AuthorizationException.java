package com.insanebiz.platform.exception;

/**
 * Base exception class for authorization errors.
 * All authorization exceptions should extend this class.
 */
public class AuthorizationException extends RuntimeException {
    
    private final String errorCode;
    
    public AuthorizationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public AuthorizationException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
