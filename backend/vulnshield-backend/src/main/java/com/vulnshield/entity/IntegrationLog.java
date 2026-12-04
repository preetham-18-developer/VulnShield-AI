package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "integration_logs", indexes = {
        @Index(name = "idx_integration_log_created", columnList = "created_at"),
        @Index(name = "idx_integration_log_system_status", columnList = "integration_system, status")
})
public class IntegrationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "integration_system", nullable = false, length = 30)
    private IntegrationSystem integrationSystem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IntegrationDirection direction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IntegrationStatus status;

    @Column(name = "operation", length = 150)
    private String operation;

    @Column(name = "external_record_id", length = 150)
    private String externalRecordId;

    @Column(name = "correlation_id", length = 150)
    private String correlationId;

    @Column(name = "request_summary", columnDefinition = "TEXT")
    private String requestSummary;

    @Column(name = "response_summary", columnDefinition = "TEXT")
    private String responseSummary;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
