package com.vulnshield.dto.response;

import com.vulnshield.entity.RemediationPlanStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Saved remediation plan and the tasks generated from its selected actions. */
public record RemediationPlanResponse(
        Long id,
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
        List<TaskSummary> tasks,
        Instant createdAt
) {
    public record TaskSummary(
            Long taskId,
            String shortDescription,
            String assignedTeam,
            String assignedTo,
            String status,
            Instant dueAt,
            Instant scheduledStart,
            Instant scheduledEnd,
            String serviceNowSysId
    ) {
    }
}
