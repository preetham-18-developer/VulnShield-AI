package com.vulnshield.repository;

import com.vulnshield.entity.ResourceCapacity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ResourceCapacityRepository extends JpaRepository<ResourceCapacity, Long> {

    List<ResourceCapacity> findByTeamNameIgnoreCase(String teamName);

    List<ResourceCapacity> findByCapacityStartLessThanEqualAndCapacityEndGreaterThanEqual(
            Instant periodEnd,
            Instant periodStart
    );
}
