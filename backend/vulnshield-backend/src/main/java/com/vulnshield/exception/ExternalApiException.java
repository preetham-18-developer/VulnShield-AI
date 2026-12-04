package com.vulnshield.exception;

/**
 * Indicates that an upstream API returned an unusable or unsuccessful response.
 */
public class ExternalApiException extends IntegrationException {

    public ExternalApiException(String message) {
        super(message);
    }

    public ExternalApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
