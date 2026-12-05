package com.vulnshield.controller;

import com.vulnshield.entity.RemediationTask;
import com.vulnshield.entity.RemediationTaskStatus;
import com.vulnshield.service.RemediationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/remediation")
public class RemediationController {
    private final RemediationService remediationService;
    public RemediationController(RemediationService remediationService) { this.remediationService = remediationService; }

    @GetMapping("/plans/{planId}/tasks") public List<RemediationTask> getByPlan(@PathVariable Long planId) {
        return remediationService.getByPlan(planId);
    }
    @GetMapping("/teams/{team}") public List<RemediationTask> getByTeam(@PathVariable String team) {
        return remediationService.getByTeam(team);
    }
    @GetMapping("/tasks/{taskId}") public RemediationTask getById(@PathVariable Long taskId) {
        return remediationService.getById(taskId);
    }
    @PatchMapping("/tasks/{taskId}/status") public RemediationTask updateStatus(
            @PathVariable Long taskId, @RequestParam RemediationTaskStatus status) {
        return remediationService.updateStatus(taskId, status);
    }
}
