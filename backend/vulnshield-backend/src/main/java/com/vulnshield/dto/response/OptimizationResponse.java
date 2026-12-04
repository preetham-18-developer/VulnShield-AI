package com.vulnshield.dto.response;

import com.vulnshield.entity.RemediationPlanStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Result of the constraint-aware remediation optimization engine. */
public record OptimizationResponse(
        Long planId,
        String planName,
        RemediationPlanStatus status,
        BigDecimal availableEngineerHours,
        BigDecimal budgetLimit,
        Integer downtimeLimitMinutes,
        BigDecimal totalEstimatedHours,
        BigDecimal totalEstimatedCost,
        Integer totalEstimatedDowntimeMinutes,
        BigDecimal expectedRiskReduction,
        String optimizationExplanation,
        List<SelectedActionSummary> selectedActions,
        Instant createdAt
) {
    public record SelectedActionSummary(
            Long actionId,
            String actionCode,
            String title,
            BigDecimal estimatedEngineerHours,
            BigDecimal estimatedCost,
            Integer estimatedDowntimeMinutes,
            BigDecimal estimatedRiskReduction
    ) {
    }
}
