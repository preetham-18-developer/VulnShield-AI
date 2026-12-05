package com.vulnshield.client;

import com.vulnshield.exception.ExternalApiException;
import com.vulnshield.exception.IntegrationUnavailableException;
import java.net.URI;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Low-level Table API client for ServiceNow create, retrieval, and update operations.
 *
 * <p>It preserves caller-provided correlation identifiers and validates table names
 * so path data cannot inject an arbitrary endpoint. It does not determine approval,
 * assignment, SLA, or remediation completion.</p>
 */
@Component
public class ServiceNowClient {

    private final RestClient restClient;

    public ServiceNowClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    /**
     * Creates a ServiceNow Table API record.
     *
     * @param baseUrl configured ServiceNow instance URL
     * @param username configured username
     * @param password configured password
     * @param tableName ServiceNow table name
     * @param record table record payload
     * @param correlationId optional caller-provided idempotency/correlation identifier
     * @return response containing an external sys_id when returned
     */
    public ServiceNowRecordResponse createRecord(
            String baseUrl, String username, String password,
            String tableName, Object record, String correlationId) {
        validateConnection(baseUrl, username, password, tableName);
        try {
            Map<String, Object> response = restClient.post()
                    .uri(tableUri(baseUrl, tableName))
                    .headers(headers -> basicAuthAndCorrelation(headers, username, password, correlationId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(record)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<>() {});
            return fromResponse(response);
        } catch (RestClientResponseException exception) {
            throw new ExternalApiException("ServiceNow rejected or failed the record operation.", exception);
        } catch (RestClientException exception) {
            throw new IntegrationUnavailableException("ServiceNow is unavailable.", exception);
        }
    }

    /**
     * Retrieves a ServiceNow record by sys_id.
     */
    public ServiceNowRecordResponse getRecord(
            String baseUrl, String username, String password,
            String tableName, String sysId, String correlationId) {
        validateConnection(baseUrl, username, password, tableName);
        if (sysId == null || sysId.isBlank()) {
            throw new IllegalArgumentException("ServiceNow sys_id is required.");
        }
        try {
            Map<String, Object> response = restClient.get()
                    .uri(tableUri(baseUrl, tableName) + "/" + uriSafe(sysId))
                    .headers(headers -> basicAuthAndCorrelation(headers, username, password, correlationId))
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<>() {});
            return fromResponse(response);
        } catch (RestClientResponseException exception) {
            throw new ExternalApiException("ServiceNow rejected or failed the record retrieval.", exception);
        } catch (RestClientException exception) {
            throw new IntegrationUnavailableException("ServiceNow is unavailable.", exception);
        }
    }

    /**
     * Updates an existing ServiceNow record by sys_id.
     */
    public ServiceNowRecordResponse updateRecord(
            String baseUrl, String username, String password,
            String tableName, String sysId, Object record, String correlationId) {
        validateConnection(baseUrl, username, password, tableName);
        if (sysId == null || sysId.isBlank()) {
            throw new IllegalArgumentException("ServiceNow sys_id is required.");
        }
        try {
            Map<String, Object> response = restClient.patch()
                    .uri(tableUri(baseUrl, tableName) + "/" + uriSafe(sysId))
                    .headers(headers -> basicAuthAndCorrelation(headers, username, password, correlationId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(record)
                    .retrieve()
                    .body(new org.springframework.core.ParameterizedTypeReference<>() {});
            return fromResponse(response);
        } catch (RestClientResponseException exception) {
            throw new ExternalApiException("ServiceNow rejected or failed the record update.", exception);
        } catch (RestClientException exception) {
            throw new IntegrationUnavailableException("ServiceNow is unavailable.", exception);
        }
    }

   private void validateConnection(
        String baseUrl,
        String username,
        String password,
        String tableName) {

    if (baseUrl == null || baseUrl.isBlank()) {
        throw new IllegalArgumentException(
                "ServiceNow base URL is required.");
    }

    if (!baseUrl.startsWith("https://")) {
        throw new IllegalArgumentException(
                "ServiceNow URL must use HTTPS.");
    }

    if (username == null || username.isBlank()
            || password == null || password.isBlank()) {
        throw new IllegalArgumentException(
                "ServiceNow credentials are required.");
    }

    if (tableName == null ||
            !tableName.matches("[A-Za-z0-9_]+")) {
        throw new IllegalArgumentException(
                "Invalid ServiceNow table name.");
    }
}

    private URI tableUri(String baseUrl, String tableName) {
        String normalized = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        return URI.create(normalized + "api/now/table/" + tableName);
    }

    private void basicAuthAndCorrelation(
            HttpHeaders headers, String username, String password, String correlationId) {
        headers.setBasicAuth(username, password);
        if (correlationId != null && !correlationId.isBlank()) {
            headers.set("X-Correlation-ID", correlationId);
        }
    }

    private String uriSafe(String value) {
        if (!value.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid ServiceNow record identifier.");
        }
        return value;
    }

    private ServiceNowRecordResponse fromResponse(
        Map<String, Object> response) {

    if (response == null) {
        throw new ExternalApiException(
                "ServiceNow returned an empty response.");
    }

    Object result = response.get("result");

    if (!(result instanceof Map<?, ?> resultMap)) {
        throw new ExternalApiException(
                "ServiceNow returned a malformed response.");
    }

    Object sysId = resultMap.get("sys_id");

    Map<String, Object> fields = new java.util.LinkedHashMap<>();

    resultMap.forEach((key, value) ->
            fields.put(String.valueOf(key), value));

    return new ServiceNowRecordResponse(
            sysId instanceof String value ? value : null,
            java.util.Collections.unmodifiableMap(fields));
}
    /**
     * Safe subset of a ServiceNow record response.
     */
    public record ServiceNowRecordResponse(String sysId, Map<String, Object> fields) {
    }
}
