package com.vulnshield.client;

import com.vulnshield.exception.ExternalApiException;
import com.vulnshield.exception.IntegrationUnavailableException;
import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Low-level HTTP client for Gemini-compatible generate-content endpoints.
 *
 * <p>The client owns request serialization and upstream error translation. It
 * deliberately does not interpret business evidence or make remediation decisions.
 * The endpoint and API key are supplied by the application/integration caller,
 * so no model name or secret is hardcoded in this class.</p>
 */
@Component
public class GeminiClient {

    private final RestClient restClient;

    public GeminiClient(RestClient.Builder restClientBuilder) {
        this.restClient = restClientBuilder.build();
    }

    /**
     * Sends a Gemini request and returns the raw JSON response body.
     *
     * @param endpoint complete Gemini generate-content URL
     * @param apiKey bearer/API key configured outside this class
     * @param requestPayload typed API request payload
     * @return non-null response body
     * @throws IllegalArgumentException if endpoint or payload configuration is missing
     * @throws IntegrationUnavailableException if the upstream cannot be reached or times out
     * @throws ExternalApiException if the upstream returns an unsuccessful or unusable response
     */
    public String generateContent(String endpoint, String apiKey, GeminiRequest requestPayload) {
        validate(endpoint, apiKey, requestPayload);
        try {
            return restClient.post()
                    .uri(URI.create(endpoint))
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(requestPayload)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException exception) {
            throw new ExternalApiException("Gemini returned an unsuccessful HTTP response.", exception);
        } catch (RestClientException exception) {
            throw new IntegrationUnavailableException("Gemini integration is unavailable.", exception);
        }
    }

    private void validate(String endpoint, String apiKey, GeminiRequest requestPayload) {
        if (endpoint == null || endpoint.isBlank()) {
            throw new IllegalArgumentException("Gemini endpoint is required.");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Gemini API key is required.");
        }
        if (requestPayload == null) {
            throw new IllegalArgumentException("Gemini request payload is required.");
        }
    }

    /**
     * Minimal Gemini generate-content request contract.
     *
     * @param contents ordered prompt/content parts
     */
    public record GeminiRequest(java.util.List<GeminiContent> contents) {
        public record GeminiContent(java.util.List<GeminiPart> parts) {
        }

        public record GeminiPart(String text) {
        }
    }
}
