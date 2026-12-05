package com.vulnshield.service;

import com.vulnshield.dto.request.VerificationRequest;
import com.vulnshield.entity.*;
import com.vulnshield.repository.FindingRepository;
import com.vulnshield.repository.RemediationTaskRepository;
import com.vulnshield.repository.VerificationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class VerificationService {
    private final VerificationRepository verificationRepository;
    private final RemediationTaskRepository taskRepository;
    private final FindingRepository findingRepository;

    public VerificationService(VerificationRepository verificationRepository,
                               RemediationTaskRepository taskRepository,
                               FindingRepository findingRepository) {
        this.verificationRepository = verificationRepository;
        this.taskRepository = taskRepository;
        this.findingRepository = findingRepository;
    }

    public VerificationRecord submit(VerificationRequest request) {
        if (request == null || request.remediationTaskId() == null || request.result() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Task ID and verification result are required");
        }
        RemediationTask task = taskRepository.findById(request.remediationTaskId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Remediation task not found"));
        VerificationRecord record = new VerificationRecord();
        record.setRemediationTask(task);
        record.setResult(request.result());
        record.setEvidenceReference(request.evidenceReference());
        record.setVerificationNotes(request.verificationNotes());
        record.setVerifiedBy(request.verifiedBy());
        record.setVerifiedAt(Instant.now());
        if (request.findingId() != null) {
            VulnerabilityFinding finding = findingRepository.findById(request.findingId()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Finding not found"));
            record.setFinding(finding);
            if (request.result() == VerificationResult.PASSED) finding.setStatus(FindingStatus.RESOLVED);
            else if (request.result() == VerificationResult.FAILED) finding.setStatus(FindingStatus.IN_REMEDIATION);
            findingRepository.save(finding);
        }
        if (request.result() == VerificationResult.PASSED) task.setStatus(RemediationTaskStatus.COMPLETED);
        else if (request.result() == VerificationResult.FAILED) task.setStatus(RemediationTaskStatus.FAILED);
        task.setLastSyncAt(Instant.now());
        taskRepository.save(task);
        return verificationRepository.save(record);
    }

    @Transactional(readOnly = true)
    public List<VerificationRecord> getByTask(Long taskId) {
        return verificationRepository.findByRemediationTask_IdOrderByVerifiedAtDesc(taskId);
    }
}
