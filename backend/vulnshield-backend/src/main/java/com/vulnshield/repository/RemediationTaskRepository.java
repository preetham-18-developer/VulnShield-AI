package com.vulnshield.repository;

import com.vulnshield.entity.RemediationTask;
import com.vulnshield.entity.RemediationTaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RemediationTaskRepository extends JpaRepository<RemediationTask, Long> {

    List<RemediationTask> findByPlan_Id(Long planId);

    List<RemediationTask> findByStatusOrderByDueAtAsc(RemediationTaskStatus status);

    List<RemediationTask> findByAssignedTeamIgnoreCase(String assignedTeam);

    List<RemediationTask> findByDueAtBeforeAndStatusIn(
            Instant currentTime,
            Collection<RemediationTaskStatus> statuses
    );

    Optional<RemediationTask> findByServiceNowSysId(String serviceNowSysId);
}
