package com.vulnshield.exception;

import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Maps VulnShield exceptions and common framework failures to safe REST responses.
 *
 * <p>This class intentionally does not return exception stack traces, upstream
 * response bodies, database errors, credentials, or authorization headers.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception, WebRequest request) {
        return response(HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND",
                "The requested resource was not found.", request);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class,
            IllegalArgumentException.class, InvalidCsvException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(
            Exception exception, WebRequest request) {
        return response(HttpStatus.BAD_REQUEST, "INVALID_REQUEST",
                "The request is invalid.", request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMalformedJson(
            HttpMessageNotReadableException exception, WebRequest request) {
        return response(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST",
                "The request body could not be read.", request);
    }

    @ExceptionHandler(IntegrationUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleIntegrationUnavailable(
            IntegrationUnavailableException exception, WebRequest request) {
        return response(HttpStatus.SERVICE_UNAVAILABLE, "INTEGRATION_UNAVAILABLE",
                "An external integration is currently unavailable.", request);
    }

    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ErrorResponse> handleExternalApi(
            ExternalApiException exception, WebRequest request) {
        return response(HttpStatus.BAD_GATEWAY, "EXTERNAL_API_ERROR",
                "An external service returned an invalid response.", request);
    }

    @ExceptionHandler(IntegrationException.class)
    public ResponseEntity<ErrorResponse> handleIntegration(
            IntegrationException exception, WebRequest request) {
        return response(HttpStatus.BAD_GATEWAY, "INTEGRATION_ERROR",
                "The external integration request could not be completed.", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception exception, WebRequest request) {
        log.error("Unhandled exception while processing request.", exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "An unexpected error occurred.", request);
    }

    private ResponseEntity<ErrorResponse> response(
            HttpStatus status, String errorType, String message, WebRequest request) {
        String path = request instanceof ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI()
                : null;
        return ResponseEntity.status(status).body(
                new ErrorResponse(Instant.now(), status.value(), errorType, message, path, null));
    }
}
