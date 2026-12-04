package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "cpe_matches", indexes = {
        @Index(name = "idx_cpe_vendor_product", columnList = "vendor, product"),
        @Index(name = "idx_cpe_vulnerability", columnList = "vulnerability_id")
})
public class CpeMatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vulnerability_id", nullable = false)
    private Vulnerability vulnerability;

    @Column(name = "criteria", nullable = false, length = 1000)
    private String criteria;

    @Column(name = "match_criteria_id", length = 100)
    private String matchCriteriaId;

    @Column(name = "vendor", length = 255)
    private String vendor;

    @Column(name = "product", length = 255)
    private String product;

    @Column(name = "version", length = 255)
    private String version;

    @Column(name = "version_start_including", length = 255)
    private String versionStartIncluding;

    @Column(name = "version_start_excluding", length = 255)
    private String versionStartExcluding;

    @Column(name = "version_end_including", length = 255)
    private String versionEndIncluding;

    @Column(name = "version_end_excluding", length = 255)
    private String versionEndExcluding;

    @Column(name = "vulnerable", nullable = false)
    private boolean vulnerable = true;
}
