package com.vulnshield.dto.response;

import com.vulnshield.entity.FindingStatus;
import com.vulnshield.entity.RiskPriority;
import java.math.BigDecimal;
import java.time.Instant;

/** API representation of a CVE-to-asset finding with its latest risk summary. */
public record FindingResponse(
        Long id,
        Long assetId,
        String assetTag,
        String assetName,
        Long vulnerabilityId,
        String cveId,
        FindingStatus status,
        String matchConfidence,
        String matchEvidence,
        Instant firstDetectedAt,
        Instant lastDetectedAt,
        BigDecimal latestRiskScore,
        RiskPriority latestRiskPriority
) {
}
