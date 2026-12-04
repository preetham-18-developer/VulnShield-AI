package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "remediation_plans")
public class RemediationPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plan_name", nullable = false, length = 200)
    private String planName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RemediationPlanStatus status = RemediationPlanStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resource_capacity_id")
    private ResourceCapacity resourceCapacity;

    @ManyToMany
    @JoinTable(name = "remediation_plan_actions",
            joinColumns = @JoinColumn(name = "remediation_plan_id"),
            inverseJoinColumns = @JoinColumn(name = "remediation_action_id"))
    private Set<RemediationAction> selectedActions = new HashSet<>();

    @Column(name = "available_engineer_hours", precision = 10, scale = 2)
    private BigDecimal availableEngineerHours;

    @Column(name = "budget_limit", precision = 14, scale = 2)
    private BigDecimal budgetLimit;

    @Column(name = "downtime_limit_minutes")
    private Integer downtimeLimitMinutes;

    @Column(name = "total_estimated_hours", precision = 10, scale = 2)
    private BigDecimal totalEstimatedHours;

    @Column(name = "total_estimated_cost", precision = 14, scale = 2)
    private BigDecimal totalEstimatedCost;

    @Column(name = "total_estimated_downtime_minutes")
    private Integer totalEstimatedDowntimeMinutes;

    @Column(name = "expected_risk_reduction", precision = 10, scale = 2)
    private BigDecimal expectedRiskReduction;

    @Column(name = "optimization_explanation", columnDefinition = "TEXT")
    private String optimizationExplanation;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "plan")
    private List<RemediationTask> tasks = new ArrayList<>();
}
