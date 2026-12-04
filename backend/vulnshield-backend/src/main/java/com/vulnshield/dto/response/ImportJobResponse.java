package com.vulnshield.dto.response;

import com.vulnshield.entity.ImportSource;
import com.vulnshield.entity.ImportStatus;
import java.time.Instant;

/** Progress and result summary for a CSV import job. */
public record ImportJobResponse(
        Long id,
        ImportSource source,
        String fileName,
        ImportStatus status,
        Long totalRecords,
        Long processedRecords,
        Long successfulRecords,
        Long failedRecords,
        String errorSummary,
        Instant startedAt,
        Instant completedAt
) {
}
