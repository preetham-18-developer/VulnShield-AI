package com.vulnshield.exception;

/**
 * Base exception for failures caused by a VulnShield external integration.
 *
 * <p>Integration implementations use this type to distinguish a safe, retryable
 * upstream failure from an internal application failure. It preserves the
 * original exception for server-side diagnosis without exposing upstream details
 * to API consumers.</p>
 */
public class IntegrationException extends RuntimeException {

    public IntegrationException(String message) {
        super(message);
    }

    public IntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
