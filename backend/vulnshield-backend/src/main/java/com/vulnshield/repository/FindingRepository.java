package com.vulnshield.repository;

import com.vulnshield.entity.FindingStatus;
import com.vulnshield.entity.VulnerabilityFinding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FindingRepository extends JpaRepository<VulnerabilityFinding, Long> {

    List<VulnerabilityFinding> findByAsset_Id(Long assetId);

    List<VulnerabilityFinding> findByVulnerability_Id(Long vulnerabilityId);

    List<VulnerabilityFinding> findByStatus(FindingStatus status);

    boolean existsByAsset_IdAndVulnerability_Id(Long assetId, Long vulnerabilityId);
}
