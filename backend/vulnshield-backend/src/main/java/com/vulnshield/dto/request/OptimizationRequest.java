package com.vulnshield.dto.request;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Input constraints and candidate actions for a remediation optimization run. */
public record OptimizationRequest(
        String planName,
        Long resourceCapacityId,
        BigDecimal availableEngineerHours,
        BigDecimal budgetLimit,
        Integer downtimeLimitMinutes,
        List<Long> remediationActionIds,
        Instant planningStart,
        Instant planningEnd
) {
}
