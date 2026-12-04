package com.vulnshield.dto.response;

import java.math.BigDecimal;

/** High-level metrics shown on the VulnShield AI dashboard. */
public record DashboardResponse(
        long totalAssets,
        long totalVulnerabilities,
        long totalFindings,
        long openFindings,
        long criticalFindings,
        long highFindings,
        long openRemediationTasks,
        long overdueRemediationTasks,
        BigDecimal averageRiskScore,
        BigDecimal totalExpectedRiskReduction
) {
}
