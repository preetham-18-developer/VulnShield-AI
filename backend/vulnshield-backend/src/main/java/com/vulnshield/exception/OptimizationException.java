package com.vulnshield.exception;

/**
 * Indicates that remediation optimization cannot be completed.
 */
public class OptimizationException extends RuntimeException {

    public OptimizationException(String message) {
        super(message);
    }

    public OptimizationException(String message, Throwable cause) {
        super(message, cause);
    }
}
