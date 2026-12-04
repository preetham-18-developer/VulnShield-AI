package com.vulnshield.exception;

/**
 * Indicates that a requested VulnShield resource does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
