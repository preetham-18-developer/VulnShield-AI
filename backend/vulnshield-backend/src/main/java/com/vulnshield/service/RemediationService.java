package com.vulnshield.service;

import com.vulnshield.entity.RemediationTask;
import com.vulnshield.entity.RemediationTaskStatus;
import com.vulnshield.repository.RemediationTaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class RemediationService {
    private final RemediationTaskRepository taskRepository;

    public RemediationService(RemediationTaskRepository taskRepository) { this.taskRepository = taskRepository; }

    @Transactional(readOnly = true)
    public List<RemediationTask> getByPlan(Long planId) { return taskRepository.findByPlan_Id(planId); }

    @Transactional(readOnly = true)
    public List<RemediationTask> getByTeam(String team) { return taskRepository.findByAssignedTeamIgnoreCase(team); }

    @Transactional(readOnly = true)
    public RemediationTask getById(Long id) {
        return taskRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Remediation task not found: " + id));
    }

    public RemediationTask updateStatus(Long id, RemediationTaskStatus status) {
        if (status == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Task status is required");
        RemediationTask task = getById(id);
        task.setStatus(status);
        task.setLastSyncAt(Instant.now());
        return taskRepository.save(task);
    }
}
