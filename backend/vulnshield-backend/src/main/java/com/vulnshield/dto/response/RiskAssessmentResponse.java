package com.vulnshield.dto.response;

import com.vulnshield.entity.RiskPriority;
import java.math.BigDecimal;
import java.time.Instant;

/** Detailed, explainable risk-score breakdown for a vulnerability finding. */
public record RiskAssessmentResponse(
        Long id,
        Long findingId,
        String cveId,
        BigDecimal cvssPoints,
        BigDecimal epssPoints,
        BigDecimal kevPoints,
        BigDecimal assetCriticalityPoints,
        BigDecimal internetExposurePoints,
        BigDecimal totalScore,
        RiskPriority priority,
        boolean scoreComplete,
        String missingDataNotes,
        String calculationVersion,
        Instant assessedAt
) {
}
