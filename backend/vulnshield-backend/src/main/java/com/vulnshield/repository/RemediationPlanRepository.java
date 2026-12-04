package com.vulnshield.repository;

import com.vulnshield.entity.RemediationPlan;
import com.vulnshield.entity.RemediationPlanStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RemediationPlanRepository extends JpaRepository<RemediationPlan, Long> {

    List<RemediationPlan> findByStatusOrderByCreatedAtDesc(RemediationPlanStatus status);

    List<RemediationPlan> findByResourceCapacity_Id(Long resourceCapacityId);
}
