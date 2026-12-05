package com.vulnshield.service;

import com.vulnshield.dto.request.OptimizationRequest;
import com.vulnshield.entity.RemediationAction;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ConstraintValidationService {
    public void validate(OptimizationRequest request, List<RemediationAction> actions,
                         BigDecimal availableHours, BigDecimal budgetLimit, Integer downtimeLimit) {
        if (request == null) throw new IllegalArgumentException("Optimization request is required");
        if (actions == null || actions.isEmpty()) throw new IllegalArgumentException("At least one remediation action is required");
        if (availableHours == null || availableHours.signum() <= 0)
            throw new IllegalArgumentException("Available engineer hours must be greater than zero");
        if (budgetLimit != null && budgetLimit.signum() < 0)
            throw new IllegalArgumentException("Budget limit cannot be negative");
        if (downtimeLimit != null && downtimeLimit < 0)
            throw new IllegalArgumentException("Downtime limit cannot be negative");
        if (request.planningStart() != null && request.planningEnd() != null
                && !request.planningEnd().isAfter(request.planningStart()))
            throw new IllegalArgumentException("Planning end must be after planning start");
        for (RemediationAction action : actions) {
            if (action.getEstimatedEngineerHours() == null || action.getEstimatedEngineerHours().signum() < 0)
                throw new IllegalArgumentException("Each action must have non-negative estimated engineer hours");
            if (action.getEstimatedRiskReduction() == null || action.getEstimatedRiskReduction().signum() < 0)
                throw new IllegalArgumentException("Each action must have non-negative estimated risk reduction");
        }
    }
}
