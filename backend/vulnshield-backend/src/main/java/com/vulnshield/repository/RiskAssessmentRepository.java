package com.vulnshield.repository;

import com.vulnshield.entity.RiskAssessment;
import com.vulnshield.entity.RiskPriority;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {

    List<RiskAssessment> findByPriorityOrderByTotalScoreDesc(RiskPriority priority);

    List<RiskAssessment> findByFinding_IdOrderByAssessedAtDesc(Long findingId);

    Optional<RiskAssessment> findTopByFinding_IdOrderByAssessedAtDesc(Long findingId);
}
