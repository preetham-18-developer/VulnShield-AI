package com.vulnshield.service;

import com.vulnshield.entity.RemediationAction;
import com.vulnshield.entity.RemediationPlan;
import com.vulnshield.entity.RemediationTask;
import com.vulnshield.entity.RemediationTaskStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScheduleGenerationService {
    /** Builds a simple sequential draft schedule. It does not execute patches or approve change windows. */
    public List<RemediationTask> generateDraftTasks(RemediationPlan plan, List<RemediationAction> actions,
                                                     Instant planningStart, Instant planningEnd,
                                                     String assignedTeam) {
        Instant cursor = planningStart == null ? Instant.now() : planningStart;
        List<RemediationTask> tasks = new ArrayList<>();
        for (RemediationAction action : actions) {
            BigDecimal hours = action.getEstimatedEngineerHours() == null
                    ? BigDecimal.ZERO : action.getEstimatedEngineerHours();
            long seconds = hours.multiply(BigDecimal.valueOf(3600)).longValue();
            Instant end = cursor.plusSeconds(seconds);
            if (planningEnd != null && end.isAfter(planningEnd)) {
                throw new IllegalArgumentException("Selected remediation actions exceed the planning time window");
            }
            RemediationTask task = new RemediationTask();
            task.setPlan(plan);
            task.setRemediationAction(action);
            task.setShortDescription(action.getTitle());
            task.setAssignedTeam(assignedTeam);
            task.setStatus(RemediationTaskStatus.OPEN);
            task.setScheduledStart(cursor);
            task.setScheduledEnd(end);
            task.setDueAt(end);
            tasks.add(task);
            cursor = end;
        }
        return tasks;
    }
}
