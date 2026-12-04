package com.vulnshield.exception;

/**
 * Indicates that uploaded CSV content is not valid for VulnShield import.
 */
public class InvalidCsvException extends RuntimeException {

    public InvalidCsvException(String message) {
        super(message);
    }

    public InvalidCsvException(String message, Throwable cause) {
        super(message, cause);
    }
}
