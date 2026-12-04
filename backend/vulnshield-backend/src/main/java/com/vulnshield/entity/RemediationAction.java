package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "remediation_actions")
public class RemediationAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "action_code", nullable = false, unique = true, length = 100)
    private String actionCode;

    @Column(name = "title", nullable = false, length = 250)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "action_type", nullable = false, length = 30)
    private RemediationActionType actionType = RemediationActionType.OTHER;

    @Column(name = "vendor", length = 255)
    private String vendor;

    @Column(name = "product", length = 255)
    private String product;

    @Column(name = "target_version", length = 255)
    private String targetVersion;

    @Column(name = "estimated_engineer_hours", precision = 10, scale = 2)
    private BigDecimal estimatedEngineerHours;

    @Column(name = "estimated_cost", precision = 14, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "estimated_downtime_minutes")
    private Integer estimatedDowntimeMinutes;

    @Column(name = "estimated_risk_reduction", precision = 8, scale = 2)
    private BigDecimal estimatedRiskReduction;

    // One shared action may address several findings.
    @ManyToMany
    @JoinTable(name = "remediation_action_findings",
            joinColumns = @JoinColumn(name = "remediation_action_id"),
            inverseJoinColumns = @JoinColumn(name = "finding_id"))
    private Set<VulnerabilityFinding> addressedFindings = new HashSet<>();
}
