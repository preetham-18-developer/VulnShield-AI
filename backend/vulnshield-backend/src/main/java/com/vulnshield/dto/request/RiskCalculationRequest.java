package com.vulnshield.dto.request;

import java.util.List;

/** Request to calculate or refresh risk assessments for selected findings. */
public record RiskCalculationRequest(
        List<Long> findingIds,
        boolean recalculateExisting,
        String calculationVersion
) {
}
