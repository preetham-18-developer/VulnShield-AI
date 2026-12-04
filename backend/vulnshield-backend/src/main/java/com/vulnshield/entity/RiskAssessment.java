package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "risk_assessments", indexes = {
        @Index(name = "idx_risk_score", columnList = "total_score"),
        @Index(name = "idx_risk_priority", columnList = "priority")
})
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "finding_id", nullable = false)
    private VulnerabilityFinding finding;

    @Column(name = "cvss_points", precision = 6, scale = 2)
    private BigDecimal cvssPoints;

    @Column(name = "epss_points", precision = 6, scale = 2)
    private BigDecimal epssPoints;

    @Column(name = "kev_points", precision = 6, scale = 2)
    private BigDecimal kevPoints;

    @Column(name = "asset_criticality_points", precision = 6, scale = 2)
    private BigDecimal assetCriticalityPoints;

    @Column(name = "internet_exposure_points", precision = 6, scale = 2)
    private BigDecimal internetExposurePoints;

    @Column(name = "total_score", precision = 6, scale = 2)
    private BigDecimal totalScore;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RiskPriority priority;

    @Column(name = "score_complete", nullable = false)
    private boolean scoreComplete = true;

    @Column(name = "missing_data_notes", columnDefinition = "TEXT")
    private String missingDataNotes;

    @Column(name = "calculation_version", length = 50)
    private String calculationVersion;

    @Column(name = "assessed_at", nullable = false)
    private Instant assessedAt = Instant.now();
}
