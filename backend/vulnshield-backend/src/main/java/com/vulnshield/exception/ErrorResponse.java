package com.vulnshield.exception;

import java.time.Instant;

/**
 * Stable, non-sensitive REST error representation returned by the API.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String errorType,
        String message,
        String path,
        String correlationId) {
}
