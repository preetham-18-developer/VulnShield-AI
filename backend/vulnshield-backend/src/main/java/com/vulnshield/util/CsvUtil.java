package com.vulnshield.util;

import com.vulnshield.exception.InvalidCsvException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Dependency-free CSV parsing for VulnShield import workflows.
 *
 * <p>This utility implements RFC-style quoted fields, escaped quotation marks,
 * and multiline fields without introducing a CSV library or persistence behavior.
 * It validates document structure but deliberately does not impose any
 * VulnShield-specific header names. Blank lines are currently parsed as CSV
 * records and therefore participate in row-width validation; this utility does
 * not silently skip or redefine blank records.</p>
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    /**
     * Parses CSV text using UTF-8.
     *
     * @param csvText CSV content
     * @return parsed headers and records
     * @throws InvalidCsvException if the content is empty or structurally malformed
     */
    public static CsvDocument parse(String csvText) {
        if (csvText == null) {
            throw new InvalidCsvException("CSV content must not be null.");
        }
        try (Reader reader = new StringReader(csvText)) {
            return parse(reader);
        } catch (IOException exception) {
            throw new InvalidCsvException("Could not read CSV content.", exception);
        }
    }

    /**
     * Parses CSV content from an input stream using UTF-8.
     *
     * @param inputStream CSV byte stream
     * @return parsed headers and records
     * @throws InvalidCsvException if reading or CSV structure fails
     */
    public static CsvDocument parse(InputStream inputStream) {
        return parse(inputStream, StandardCharsets.UTF_8);
    }

    /**
     * Parses CSV content from an input stream using the supplied charset.
     *
     * @param inputStream CSV byte stream
     * @param charset character encoding
     * @return parsed headers and records
     * @throws InvalidCsvException if reading or CSV structure fails
     */
    public static CsvDocument parse(InputStream inputStream, Charset charset) {
        if (inputStream == null) {
            throw new InvalidCsvException("CSV input stream must not be null.");
        }
        if (charset == null) {
            throw new InvalidCsvException("CSV charset must not be null.");
        }
        Reader reader = new InputStreamReader(inputStream, charset);
        return parse(reader);
    }

    /**
     * Parses CSV content from a reader.
     *
     * @param reader character source
     * @return parsed headers and records
     * @throws InvalidCsvException if the content is empty or structurally malformed
     */
    public static CsvDocument parse(Reader reader) {
        if (reader == null) {
            throw new InvalidCsvException("CSV reader must not be null.");
        }
        PushbackReader pushbackReader = reader instanceof PushbackReader existing
                ? existing
                : new PushbackReader(reader, 1);

        List<String> headers = null;
        List<List<String>> rowValues = new ArrayList<>();
        State state = State.START_FIELD;
        StringBuilder field = new StringBuilder();
        List<String> record = new ArrayList<>();
        boolean fieldWasQuoted = false;
        boolean recordHasContent = false;
        boolean recordEndedByLineBreak = true;
        boolean atBeginningOfInput = true;

        try {
            int current;
            while ((current = pushbackReader.read()) != -1) {
                char character = (char) current;
                if (atBeginningOfInput) {
                    atBeginningOfInput = false;
                    if (character == '\uFEFF') {
                        continue;
                    }
                }

                if (state == State.IN_QUOTED) {
                    if (character == '"') {
                        state = State.AFTER_QUOTED;
                    } else if (character == '\r') {
                        field.append('\n');
                        recordHasContent = true;
                        int next = pushbackReader.read();
                        if (next != -1) {
                            if ((char) next != '\n') {
                                pushbackReader.unread(next);
                            }
                        }
                    } else if (character == '\n') {
                        field.append('\n');
                        recordHasContent = true;
                    } else {
                        field.append(character);
                        recordHasContent = true;
                    }
                    continue;
                }

                if (state == State.AFTER_QUOTED) {
                    if (character == '"') {
                        field.append('"');
                        state = State.IN_QUOTED;
                        recordHasContent = true;
                    } else if (character == ',') {
                        record.add(finalizeField(field, fieldWasQuoted));
                        field.setLength(0);
                        fieldWasQuoted = false;
                        state = State.START_FIELD;
                        recordHasContent = true;
                        recordEndedByLineBreak = false;
                    } else if (character == '\r' || character == '\n') {
                        record.add(finalizeField(field, fieldWasQuoted));
                        field.setLength(0);
                        headers = finishRecord(headers, record, rowValues);
                        record = new ArrayList<>();
                        fieldWasQuoted = false;
                        state = State.START_FIELD;
                        recordHasContent = false;
                        recordEndedByLineBreak = true;
                        if (character == '\r') {
                            skipSingleLf(pushbackReader);
                        }
                    } else if (Character.isWhitespace(character)) {
                        // Whitespace after a closing quote is not field content.
                    } else {
                        throw malformed("Unexpected character after a closing quotation mark.");
                    }
                    continue;
                }

                if (character == ',') {
                    record.add(finalizeField(field, fieldWasQuoted));
                    field.setLength(0);
                    fieldWasQuoted = false;
                    state = State.START_FIELD;
                    recordHasContent = true;
                    recordEndedByLineBreak = false;
                } else if (character == '\r' || character == '\n') {
                    record.add(finalizeField(field, fieldWasQuoted));
                    field.setLength(0);
                    headers = finishRecord(headers, record, rowValues);
                    record = new ArrayList<>();
                    fieldWasQuoted = false;
                    state = State.START_FIELD;
                    recordHasContent = false;
                    recordEndedByLineBreak = true;
                    if (character == '\r') {
                        skipSingleLf(pushbackReader);
                    }
                } else if (character == '"' && state == State.START_FIELD) {
                    fieldWasQuoted = true;
                    state = State.IN_QUOTED;
                    recordHasContent = true;
                    recordEndedByLineBreak = false;
                } else if (character == '"') {
                    throw malformed("Quotation marks are not allowed in an unquoted field.");
                } else if (state == State.START_FIELD && Character.isWhitespace(character)) {
                    // Leading whitespace outside a quoted field is formatting whitespace.
                } else {
                    field.append(character);
                    state = State.IN_UNQUOTED;
                    recordHasContent = true;
                    recordEndedByLineBreak = false;
                }
            }
        } catch (IOException exception) {
            throw new InvalidCsvException("Could not read CSV content.", exception);
        }

        if (state == State.IN_QUOTED) {
            throw malformed("Unclosed quoted field at end of CSV.");
        }

        if (!recordEndedByLineBreak && recordHasContent) {
            record.add(finalizeField(field, fieldWasQuoted));
            headers = finishRecord(headers, record, rowValues);
        } else if (record.size() > 0) {
            record.add(finalizeField(field, fieldWasQuoted));
            headers = finishRecord(headers, record, rowValues);
        }

        if (headers == null) {
            throw new InvalidCsvException("CSV content is empty.");
        }
        if (headers.isEmpty()) {
            throw new InvalidCsvException("CSV header row is empty.");
        }

        validateHeaderRow(headers);
        validateRowWidths(headers.size(), rowValues);
        return new CsvDocument(headers, buildRows(headers, rowValues));
    }

    /**
     * Validates that each normalized header is present.
     *
     * @param document parsed CSV document
     * @param requiredHeaders header names supplied by the caller
     * @throws InvalidCsvException if one or more required headers are missing
     */
    public static void validateRequiredHeaders(
            CsvDocument document, Collection<String> requiredHeaders) {
        if (document == null) {
            throw new InvalidCsvException("CSV document must not be null.");
        }
        if (requiredHeaders == null) {
            throw new InvalidCsvException("Required header names must not be null.");
        }

        List<String> missing = new ArrayList<>();
        for (String requiredHeader : requiredHeaders) {
            if (requiredHeader == null) {
                throw new InvalidCsvException("Required header names must not contain null.");
            }
            String normalized = normalizeHeader(requiredHeader);
            if (!normalized.isEmpty() && !document.normalizedHeaderSet().contains(normalized)) {
                missing.add(normalized);
            }
        }
        if (!missing.isEmpty()) {
            throw new InvalidCsvException(
                    "Missing required CSV headers: " + String.join(", ", missing));
        }
    }

    /**
     * Validates required normalized headers supplied as individual names.
     *
     * @param document parsed CSV document
     * @param requiredHeaders header names supplied by the caller
     * @throws InvalidCsvException if one or more required headers are missing
     */
    public static void validateRequiredHeaders(
            CsvDocument document, String... requiredHeaders) {
        if (requiredHeaders == null) {
            throw new InvalidCsvException("Required header names must not be null.");
        }
        validateRequiredHeaders(document,
                Arrays.asList(requiredHeaders));
    }

    private static List<String> finishRecord(
            List<String> headers,
            List<String> record,
            List<List<String>> rowValues) {
        if (headers == null) {
            List<String> normalizedHeaders = new ArrayList<>(record.size());
            for (String header : record) {
                normalizedHeaders.add(normalizeHeader(header));
            }
            return Collections.unmodifiableList(normalizedHeaders);
        }
        List<String> immutableRecord = Collections.unmodifiableList(new ArrayList<>(record));
        rowValues.add(immutableRecord);
        return headers;
    }

    private static String finalizeField(StringBuilder field, boolean quoted) {
        String value = field.toString();
        if (quoted) {
            return value;
        }
        return value.trim();
    }

    private static void skipSingleLf(PushbackReader reader) throws IOException {
        int next = reader.read();
        if (next != -1 && (char) next != '\n') {
            reader.unread(next);
        }
    }

    private static void validateHeaderRow(List<String> headers) {
        Map<String, String> normalizedHeaders = new LinkedHashMap<>();
        for (String header : headers) {
            String value = normalizeHeader(header);
            if (value.isEmpty()) {
                throw new InvalidCsvException("CSV header names must not be empty.");
            }
            if (normalizedHeaders.putIfAbsent(value, header) != null) {
                throw new InvalidCsvException(
                        "Duplicate normalized CSV header: " + value);
            }
        }
    }

    private static void validateRowWidths(int headerCount, List<List<String>> rows) {
        for (int index = 0; index < rows.size(); index++) {
            if (rows.get(index).size() != headerCount) {
                throw new InvalidCsvException(
                        "CSV row " + (index + 2) + " has " + rows.get(index).size()
                                + " fields; expected " + headerCount + ".");
            }
        }
    }

    private static List<CsvRow> buildRows(
            List<String> headers, List<List<String>> rowValues) {
        List<String> normalizedHeaders = new ArrayList<>(headers.size());
        for (String header : headers) {
            normalizedHeaders.add(normalizeHeader(header));
        }

        List<CsvRow> rows = new ArrayList<>(rowValues.size());
        for (List<String> values : rowValues) {
            Map<String, String> byHeader = new LinkedHashMap<>();
            for (int index = 0; index < normalizedHeaders.size(); index++) {
                byHeader.put(normalizedHeaders.get(index), values.get(index));
            }
            rows.add(new CsvRow(
                    Collections.unmodifiableList(new ArrayList<>(values)),
                    Collections.unmodifiableMap(byHeader)));
        }
        return Collections.unmodifiableList(rows);
    }

    private static String normalizeHeader(String header) {
        if (header == null) {
            return "";
        }
        String value = header.trim();
        return value.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    private static InvalidCsvException malformed(String reason) {
        return new InvalidCsvException("Malformed CSV: " + reason);
    }

    private enum State {
        START_FIELD,
        IN_UNQUOTED,
        IN_QUOTED,
        AFTER_QUOTED
    }

    /**
     * Parsed CSV document.
     *
     * @param headers normalized header names
     * @param rows parsed data rows
     */
    public record CsvDocument(List<String> headers, List<CsvRow> rows) {
        public CsvDocument {
            headers = headers == null
                    ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(headers));
            rows = rows == null
                    ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(rows));
        }

        /**
         * Returns an immutable set of normalized header names.
         *
         * @return normalized header names
         */
        public Collection<String> normalizedHeaderSet() {
            return Collections.unmodifiableSet(new java.util.LinkedHashSet<>(headers));
        }
    }

    /**
     * One parsed CSV row.
     *
     * @param values fields in header-column order
     * @param valuesByHeader immutable normalized-header lookup
     */
    public record CsvRow(List<String> values, Map<String, String> valuesByHeader) {
        public CsvRow {
            values = values == null
                    ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(values));
            valuesByHeader = valuesByHeader == null
                    ? Collections.emptyMap()
                    : Collections.unmodifiableMap(new LinkedHashMap<>(valuesByHeader));
        }

        /**
         * Gets a field by its normalized header name.
         *
         * @param header normalized or raw header name
         * @return field value, or {@code null} if absent
         */
        public String get(String header) {
            if (header == null) {
                return null;
            }
            return valuesByHeader.get(normalizeHeader(header));
        }
    }
}
