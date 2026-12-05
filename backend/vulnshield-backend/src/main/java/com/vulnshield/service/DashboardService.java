package com.vulnshield.service;

import com.vulnshield.dto.response.DashboardResponse;
import com.vulnshield.entity.*;
import com.vulnshield.repository.AssetRepository;
import com.vulnshield.repository.FindingRepository;
import com.vulnshield.repository.RemediationPlanRepository;
import com.vulnshield.repository.RemediationTaskRepository;
import com.vulnshield.repository.RiskAssessmentRepository;
import com.vulnshield.repository.VulnerabilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final AssetRepository assetRepository;
    private final VulnerabilityRepository vulnerabilityRepository;
    private final FindingRepository findingRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;
    private final RemediationTaskRepository taskRepository;
    private final RemediationPlanRepository planRepository;

    public DashboardService(AssetRepository assetRepository, VulnerabilityRepository vulnerabilityRepository,
                            FindingRepository findingRepository, RiskAssessmentRepository riskAssessmentRepository,
                            RemediationTaskRepository taskRepository, RemediationPlanRepository planRepository) {
        this.assetRepository = assetRepository;
        this.vulnerabilityRepository = vulnerabilityRepository;
        this.findingRepository = findingRepository;
        this.riskAssessmentRepository = riskAssessmentRepository;
        this.taskRepository = taskRepository;
        this.planRepository = planRepository;
    }

    public DashboardResponse getSummary() {
        List<VulnerabilityFinding> findings = findingRepository.findAll();
        long openFindings = findings.stream().filter(f -> f.getStatus() == FindingStatus.OPEN
                || f.getStatus() == FindingStatus.IN_REMEDIATION).count();
        List<RiskAssessment> allAssessments = riskAssessmentRepository.findAll();
        Map<Long, RiskAssessment> latestByFinding = allAssessments.stream().filter(r -> r.getFinding() != null)
                .collect(Collectors.toMap(r -> r.getFinding().getId(), r -> r,
                        (a, b) -> a.getAssessedAt().isAfter(b.getAssessedAt()) ? a : b));
        long critical = latestByFinding.values().stream().filter(r -> r.getPriority() == RiskPriority.CRITICAL).count();
        long high = latestByFinding.values().stream().filter(r -> r.getPriority() == RiskPriority.HIGH).count();
        List<RemediationTask> tasks = taskRepository.findAll();
        long openTasks = tasks.stream().filter(t -> !terminal(t.getStatus())).count();
        long overdueTasks = tasks.stream().filter(t -> t.getDueAt() != null && t.getDueAt().isBefore(Instant.now())
                && !terminal(t.getStatus())).count();
        BigDecimal average = latestByFinding.values().stream().map(RiskAssessment::getTotalScore)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (!latestByFinding.isEmpty()) average = average.divide(BigDecimal.valueOf(latestByFinding.size()), 2, RoundingMode.HALF_UP);
        BigDecimal reduction = planRepository.findAll().stream().map(RemediationPlan::getExpectedRiskReduction)
                .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new DashboardResponse(assetRepository.count(), vulnerabilityRepository.count(), findings.size(),
                openFindings, critical, high, openTasks, overdueTasks, average, reduction);
    }

    private boolean terminal(RemediationTaskStatus status) {
        return status == RemediationTaskStatus.COMPLETED || status == RemediationTaskStatus.FAILED
                || status == RemediationTaskStatus.CANCELLED;
    }
}
