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
@Table(name = "resource_capacities")
public class ResourceCapacity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "team_name", nullable = false, length = 150)
    private String teamName;

    @Column(name = "available_engineer_hours", nullable = false, precision = 10, scale = 2)
    private BigDecimal availableEngineerHours;

    @Column(name = "budget_limit", precision = 14, scale = 2)
    private BigDecimal budgetLimit;

    @Column(name = "maximum_downtime_minutes")
    private Integer maximumDowntimeMinutes;

    @Column(name = "capacity_start", nullable = false)
    private Instant capacityStart;

    @Column(name = "capacity_end", nullable = false)
    private Instant capacityEnd;
}
