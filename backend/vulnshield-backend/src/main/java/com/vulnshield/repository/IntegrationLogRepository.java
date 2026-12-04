package com.vulnshield.repository;

import com.vulnshield.entity.IntegrationLog;
import com.vulnshield.entity.IntegrationStatus;
import com.vulnshield.entity.IntegrationSystem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IntegrationLogRepository extends JpaRepository<IntegrationLog, Long> {

    List<IntegrationLog> findByIntegrationSystemAndStatusOrderByCreatedAtDesc(
            IntegrationSystem integrationSystem,
            IntegrationStatus status
    );

    List<IntegrationLog> findByCorrelationIdOrderByCreatedAtDesc(String correlationId);
}
