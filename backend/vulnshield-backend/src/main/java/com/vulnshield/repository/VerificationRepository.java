package com.vulnshield.repository;

import com.vulnshield.entity.VerificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VerificationRepository extends JpaRepository<VerificationRecord, Long> {

    List<VerificationRecord> findByRemediationTask_IdOrderByVerifiedAtDesc(Long remediationTaskId);

    List<VerificationRecord> findByFinding_Id(Long findingId);

    Optional<VerificationRecord> findTopByRemediationTask_IdOrderByVerifiedAtDesc(Long remediationTaskId);
}
