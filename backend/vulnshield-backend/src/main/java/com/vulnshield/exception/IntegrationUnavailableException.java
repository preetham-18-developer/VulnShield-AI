package com.vulnshield.exception;

/**
 * Indicates that an external integration could not be reached or timed out.
 */
public class IntegrationUnavailableException extends IntegrationException {

    public IntegrationUnavailableException(String message) {
        super(message);
    }

    public IntegrationUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
