package com.vulnshield.service;

import com.vulnshield.dto.request.OptimizationRequest;
import com.vulnshield.dto.response.OptimizationResponse;
import com.vulnshield.entity.*;
import com.vulnshield.repository.RemediationActionRepository;
import com.vulnshield.repository.RemediationPlanRepository;
import com.vulnshield.repository.RemediationTaskRepository;
import com.vulnshield.repository.ResourceCapacityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class OptimizationService {
    private static final int EXACT_SEARCH_LIMIT = 20;
    private final RemediationActionRepository actionRepository;
    private final RemediationPlanRepository planRepository;
    private final RemediationTaskRepository taskRepository;
    private final ResourceCapacityRepository capacityRepository;
    private final ConstraintValidationService constraintValidationService;
    private final ScheduleGenerationService scheduleGenerationService;

    public OptimizationService(RemediationActionRepository actionRepository,
                               RemediationPlanRepository planRepository,
                               RemediationTaskRepository taskRepository,
                               ResourceCapacityRepository capacityRepository,
                               ConstraintValidationService constraintValidationService,
                               ScheduleGenerationService scheduleGenerationService) {
        this.actionRepository = actionRepository;
        this.planRepository = planRepository;
        this.taskRepository = taskRepository;
        this.capacityRepository = capacityRepository;
        this.constraintValidationService = constraintValidationService;
        this.scheduleGenerationService = scheduleGenerationService;
    }

    @Transactional
    public OptimizationResponse optimize(OptimizationRequest request) {
        if (request == null || request.remediationActionIds() == null || request.remediationActionIds().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select at least one remediation action");
        }
        ResourceCapacity capacity = request.resourceCapacityId() == null ? null
                : capacityRepository.findById(request.resourceCapacityId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource capacity not found"));
        BigDecimal hours = request.availableEngineerHours() != null ? request.availableEngineerHours()
                : capacity == null ? null : capacity.getAvailableEngineerHours();
        BigDecimal budget = request.budgetLimit() != null ? request.budgetLimit()
                : capacity == null ? null : capacity.getBudgetLimit();
        Integer downtime = request.downtimeLimitMinutes() != null ? request.downtimeLimitMinutes()
                : capacity == null ? null : capacity.getMaximumDowntimeMinutes();
        if (hours == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Provide availableEngineerHours or a resourceCapacityId with available hours");

        List<RemediationAction> actions = actionRepository.findAllById(request.remediationActionIds());
        if (actions.size() != new HashSet<>(request.remediationActionIds()).size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more remediation action IDs are invalid");
        }
        constraintValidationService.validate(request, actions, hours, budget, downtime);

        List<RemediationAction> selected = selectActions(actions, hours,
                budget == null ? new BigDecimal("999999999999") : budget,
                downtime == null ? Integer.MAX_VALUE : downtime);

        RemediationPlan plan = new RemediationPlan();
        plan.setPlanName(request.planName() == null || request.planName().isBlank()
                ? "VulnShield Optimized Plan " + System.currentTimeMillis() : request.planName());
        plan.setStatus(RemediationPlanStatus.OPTIMIZED);
        plan.setResourceCapacity(capacity);
        plan.setSelectedActions(new HashSet<>(selected));
        plan.setAvailableEngineerHours(hours);
        plan.setBudgetLimit(budget);
        plan.setDowntimeLimitMinutes(downtime);
        plan.setTotalEstimatedHours(sumHours(selected));
        plan.setTotalEstimatedCost(sumCost(selected));
        plan.setTotalEstimatedDowntimeMinutes(sumDowntime(selected));
        plan.setExpectedRiskReduction(sumRiskReduction(selected));
        plan.setOptimizationExplanation("Selected " + selected.size() + " action(s) within the supplied engineer-hour, budget and downtime constraints. "
                + (actions.size() > EXACT_SEARCH_LIMIT ? "A greedy heuristic was used because the candidate set exceeded " + EXACT_SEARCH_LIMIT + " actions." : "Exact subset search was used."));
        RemediationPlan saved = planRepository.save(plan);

        String team = capacity == null ? null : capacity.getTeamName();
        List<RemediationTask> tasks = scheduleGenerationService.generateDraftTasks(saved, selected,
                request.planningStart(), request.planningEnd(), team);
        taskRepository.saveAll(tasks);
        saved.setTasks(tasks);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OptimizationResponse getPlan(Long planId) {
        RemediationPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Remediation plan not found"));
        plan.setTasks(taskRepository.findByPlan_Id(planId));
        return toResponse(plan);
    }

    private List<RemediationAction> selectActions(List<RemediationAction> actions, BigDecimal hours,
                                                   BigDecimal budget, int downtime) {
        if (actions.size() <= EXACT_SEARCH_LIMIT) {
            Search search = new Search(actions, hours, budget, downtime);
            search.run(0, new ArrayList<>(), BigDecimal.ZERO, BigDecimal.ZERO, 0, BigDecimal.ZERO);
            return search.best;
        }
        List<RemediationAction> ordered = new ArrayList<>(actions);
        ordered.sort((a, b) -> ratio(b).compareTo(ratio(a)));
        List<RemediationAction> selected = new ArrayList<>();
        BigDecimal usedHours = BigDecimal.ZERO, usedBudget = BigDecimal.ZERO, risk = BigDecimal.ZERO;
        int usedDowntime = 0;
        for (RemediationAction action : ordered) {
            BigDecimal h = value(action.getEstimatedEngineerHours());
            BigDecimal c = value(action.getEstimatedCost());
            int d = value(action.getEstimatedDowntimeMinutes());
            if (usedHours.add(h).compareTo(hours) <= 0 && usedBudget.add(c).compareTo(budget) <= 0
                    && (long) usedDowntime + d <= downtime) {
                selected.add(action); usedHours = usedHours.add(h); usedBudget = usedBudget.add(c);
                usedDowntime += d; risk = risk.add(value(action.getEstimatedRiskReduction()));
            }
        }
        return selected;
    }

    private BigDecimal ratio(RemediationAction a) {
        BigDecimal effort = value(a.getEstimatedEngineerHours()).add(value(a.getEstimatedCost()).divide(BigDecimal.valueOf(1000), 4, RoundingMode.HALF_UP))
                .add(BigDecimal.valueOf(Math.max(0, value(a.getEstimatedDowntimeMinutes()))).divide(BigDecimal.valueOf(60), 4, RoundingMode.HALF_UP));
        if (effort.signum() == 0) return value(a.getEstimatedRiskReduction());
        return value(a.getEstimatedRiskReduction()).divide(effort, 6, RoundingMode.HALF_UP);
    }

    private BigDecimal sumHours(List<RemediationAction> a) { return a.stream().map(x -> value(x.getEstimatedEngineerHours())).reduce(BigDecimal.ZERO, BigDecimal::add); }
    private BigDecimal sumCost(List<RemediationAction> a) { return a.stream().map(x -> value(x.getEstimatedCost())).reduce(BigDecimal.ZERO, BigDecimal::add); }
    private BigDecimal sumRiskReduction(List<RemediationAction> a) { return a.stream().map(x -> value(x.getEstimatedRiskReduction())).reduce(BigDecimal.ZERO, BigDecimal::add); }
    private Integer sumDowntime(List<RemediationAction> a) { return a.stream().mapToInt(x -> value(x.getEstimatedDowntimeMinutes())).sum(); }
    private BigDecimal value(BigDecimal v) { return v == null ? BigDecimal.ZERO : v; }
    private int value(Integer v) { return v == null ? 0 : v; }

    private OptimizationResponse toResponse(RemediationPlan p) {
        List<OptimizationResponse.SelectedActionSummary> summaries = p.getSelectedActions().stream()
                .map(a -> new OptimizationResponse.SelectedActionSummary(a.getId(), a.getActionCode(), a.getTitle(),
                        a.getEstimatedEngineerHours(), a.getEstimatedCost(), a.getEstimatedDowntimeMinutes(),
                        a.getEstimatedRiskReduction())).toList();
        return new OptimizationResponse(p.getId(), p.getPlanName(), p.getStatus(), p.getAvailableEngineerHours(),
                p.getBudgetLimit(), p.getDowntimeLimitMinutes(), p.getTotalEstimatedHours(), p.getTotalEstimatedCost(),
                p.getTotalEstimatedDowntimeMinutes(), p.getExpectedRiskReduction(), p.getOptimizationExplanation(),
                summaries, p.getCreatedAt());
    }

    private static class Search {
        private final List<RemediationAction> actions;
        private final BigDecimal maxHours, maxBudget;
        private final int maxDowntime;
        private List<RemediationAction> best = new ArrayList<>();
        private BigDecimal bestRisk = BigDecimal.ZERO;

        private Search(List<RemediationAction> actions, BigDecimal maxHours, BigDecimal maxBudget, int maxDowntime) {
            this.actions = actions; this.maxHours = maxHours; this.maxBudget = maxBudget; this.maxDowntime = maxDowntime;
        }

        private void run(int index, List<RemediationAction> chosen, BigDecimal hours, BigDecimal budget,
                         int downtime, BigDecimal risk) {
            if (index == actions.size()) {
                if (risk.compareTo(bestRisk) > 0) { bestRisk = risk; best = new ArrayList<>(chosen); }
                return;
            }
            run(index + 1, chosen, hours, budget, downtime, risk);
            RemediationAction a = actions.get(index);
            BigDecimal h = a.getEstimatedEngineerHours() == null ? BigDecimal.ZERO : a.getEstimatedEngineerHours();
            BigDecimal c = a.getEstimatedCost() == null ? BigDecimal.ZERO : a.getEstimatedCost();
            int d = a.getEstimatedDowntimeMinutes() == null ? 0 : a.getEstimatedDowntimeMinutes();
            if (hours.add(h).compareTo(maxHours) <= 0 && budget.add(c).compareTo(maxBudget) <= 0
                    && (long) downtime + d <= maxDowntime) {
                chosen.add(a);
                BigDecimal r = a.getEstimatedRiskReduction() == null ? BigDecimal.ZERO : a.getEstimatedRiskReduction();
                run(index + 1, chosen, hours.add(h), budget.add(c), downtime + d, risk.add(r));
                chosen.remove(chosen.size() - 1);
            }
        }
    }
}
