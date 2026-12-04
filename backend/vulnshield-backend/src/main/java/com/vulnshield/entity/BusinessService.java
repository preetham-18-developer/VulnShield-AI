package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "business_services")
public class BusinessService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "service_name", nullable = false, unique = true, length = 150)
    private String serviceName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssetCriticality criticality = AssetCriticality.MEDIUM;

    @Column(name = "owner_team", length = 150)
    private String ownerTeam;

    @Column(name = "max_tolerable_downtime_minutes")
    private Integer maxTolerableDowntimeMinutes;
}
