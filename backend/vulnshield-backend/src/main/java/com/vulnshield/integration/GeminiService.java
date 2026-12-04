package com.vulnshield.integration;

import com.vulnshield.client.GeminiClient;
import com.vulnshield.exception.ExternalApiException;
import com.vulnshield.exception.IntegrationUnavailableException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Integration orchestration for optional Gemini-generated explanations.
 *
 * <p>The service prepares evidence-only prompts, calls the low-level Gemini client,
 * and validates that the result is usable. AI output is advisory only and cannot
 * alter CVSS, EPSS, KEV, verification, approval, or execution state.</p>
 */
@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final GeminiClient geminiClient;

    public GeminiService(GeminiClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    /**
     * Requests optional AI guidance and returns a controlled fallback on any failure.
     *
     * @param endpoint complete configured Gemini endpoint
     * @param apiKey configured Gemini credential
     * @param evidence verified vulnerability and asset evidence
     * @return advisory guidance or an unavailable result
     */
    public GeminiResult generateGuidance(String endpoint, String apiKey, Evidence evidence) {
        if (evidence == null) {
            return GeminiResult.unavailable("No evidence was available for Gemini.");
        }
        try {
            String prompt = buildPrompt(evidence);
            GeminiClient.GeminiRequest request = new GeminiClient.GeminiRequest(
                    List.of(new GeminiClient.GeminiRequest.GeminiContent(
                            List.of(new GeminiClient.GeminiRequest.GeminiPart(prompt)))));
            String rawResponse = geminiClient.generateContent(endpoint, apiKey, request);
            return parseResponse(rawResponse);
        } catch (IntegrationUnavailableException exception) {
            log.warn("Gemini integration is unavailable; continuing with local data.");
            return GeminiResult.unavailable("AI guidance is temporarily unavailable.");
        } catch (ExternalApiException exception) {
            log.warn("Gemini returned a non-usable upstream response; continuing with local data.");
            return GeminiResult.unavailable("AI guidance could not be generated.");
        } catch (IllegalArgumentException exception) {
            log.warn("Gemini request was not configured: {}", exception.getMessage());
            return GeminiResult.unavailable("AI guidance is not configured.");
        }
    }

    private String buildPrompt(Evidence evidence) {
        List<String> lines = new ArrayList<>();
        lines.add("Return only JSON with summary, businessImpact, suggestedRemediation, "
                + "assumptions, and evidenceReferences.");
        lines.add("Use only the verified evidence below. Do not invent patch versions, CVSS, "
                + "EPSS, KEV, verification, approval, or execution facts.");
        lines.add("CVE ID: " + safe(evidence.cveId()));
        lines.add("Verified description: " + safe(evidence.verifiedDescription()));
        lines.add("CVSS: " + safe(evidence.cvss()));
        lines.add("EPSS: " + safe(evidence.epss()) + "; snapshot date: " + safe(evidence.epssSnapshotDate()));
        lines.add("KEV: " + safe(evidence.kevStatus()) + "; source: " + safe(evidence.kevSource()));
        lines.add("Affected product/version evidence: " + safe(evidence.affectedProductEvidence()));
        lines.add("Asset context: " + safe(evidence.assetContext()));
        lines.add("Verified advisory text: " + safe(evidence.verifiedAdvisoryText()));
        return String.join("\n", lines);
    }

    private GeminiResult parseResponse(String rawResponse) {
        if (rawResponse == null || rawResponse.isBlank()) {
            return GeminiResult.unavailable("AI guidance response was empty.");
        }
        String text = extractText(rawResponse);
        if (text.isBlank()) {
            return GeminiResult.unavailable("AI guidance response was incomplete.");
        }
        String structuredText = extractJson(text);
        String summary = readJsonString(structuredText, "summary");
        if (summary.isBlank()) {
            log.warn("Gemini returned a response without a valid summary.");
            return GeminiResult.unavailable("AI guidance response was incomplete.");
        }
        return GeminiResult.available(
                summary,
                readJsonString(structuredText, "businessImpact"),
                readJsonString(structuredText, "suggestedRemediation"),
                readJsonStringArray(structuredText, "assumptions"),
                readJsonStringArray(structuredText, "evidenceReferences"));
    }

    private String extractText(String rawResponse) {
        int textStart = rawResponse.indexOf("\"text\"");
        if (textStart < 0) {
            return extractJson(rawResponse);
        }
        String afterName = rawResponse.substring(textStart);
        return readJsonString(afterName, "text");
    }

    private String extractJson(String text) {
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        return start >= 0 && end > start ? text.substring(start, end + 1) : text;
    }

    private String readJsonString(String json, String fieldName) {
        Pattern pattern = Pattern.compile(
                "\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher matcher = pattern.matcher(json);
        if (!matcher.find()) {
            return "";
        }
        return matcher.group(1).replace("\\\"", "\"").replace("\\n", "\n").replace("\\\\", "\\");
    }

    private List<String> readJsonStringArray(String json, String fieldName) {
        Pattern fieldPattern = Pattern.compile(
                "\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*\\[(.*?)\\]",
                Pattern.DOTALL);
        Matcher fieldMatcher = fieldPattern.matcher(json);
        if (!fieldMatcher.find()) {
            return List.of();
        }
        Pattern stringPattern = Pattern.compile("\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher stringMatcher = stringPattern.matcher(fieldMatcher.group(1));
        List<String> values = new ArrayList<>();
        while (stringMatcher.find()) {
            values.add(stringMatcher.group(1).replace("\\\"", "\"").replace("\\\\", "\\"));
        }
        return List.copyOf(values);
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "not available" : value;
    }

    public record Evidence(
            String cveId,
            String verifiedDescription,
            String cvss,
            String epss,
            String epssSnapshotDate,
            String kevStatus,
            String kevSource,
            String affectedProductEvidence,
            String assetContext,
            String verifiedAdvisoryText) {
    }

    public record GeminiResult(
            boolean available,
            String summary,
            String businessImpact,
            String suggestedRemediation,
            List<String> assumptions,
            List<String> evidenceReferences,
            String unavailableReason) {

        public static GeminiResult available(
                String summary, String businessImpact, String suggestedRemediation,
                List<String> assumptions, List<String> evidenceReferences) {
            return new GeminiResult(true, summary, businessImpact, suggestedRemediation,
                    assumptions, evidenceReferences, null);
        }

        public static GeminiResult unavailable(String reason) {
            return new GeminiResult(false, null, null, null,
                    List.of(), List.of(), reason);
        }
    }
}
