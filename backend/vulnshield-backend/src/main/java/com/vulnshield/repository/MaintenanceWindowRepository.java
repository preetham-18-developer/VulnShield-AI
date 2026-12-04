package com.vulnshield.repository;

import com.vulnshield.entity.MaintenanceWindow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface MaintenanceWindowRepository extends JpaRepository<MaintenanceWindow, Long> {

    List<MaintenanceWindow> findByApprovedTrue();

    List<MaintenanceWindow> findByBusinessService_IdAndApprovedTrue(Long businessServiceId);

    List<MaintenanceWindow> findByApprovedTrueAndStartsAtBetweenOrderByStartsAtAsc(
            Instant start,
            Instant end
    );
}
