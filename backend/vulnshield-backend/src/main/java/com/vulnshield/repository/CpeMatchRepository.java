package com.vulnshield.repository;

import com.vulnshield.entity.CpeMatch;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CpeMatchRepository
        extends JpaRepository<CpeMatch, Long> {

    List<CpeMatch> findByVendorIgnoreCaseAndProductIgnoreCase(
            String vendor, String product);

    List<CpeMatch> findByVulnerability_Id(Long vulnerabilityId);

    List<CpeMatch> findByVulnerableTrue();

    List<CpeMatch> findByCriteriaContainingIgnoreCase(
            String criteria);
}