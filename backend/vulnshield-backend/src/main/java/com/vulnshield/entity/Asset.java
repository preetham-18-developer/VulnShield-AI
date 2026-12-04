package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "assets", indexes = {
        @Index(name = "idx_asset_product_version", columnList = "vendor, product, version"),
        @Index(name = "idx_asset_criticality", columnList = "criticality")
}, uniqueConstraints = {
        @UniqueConstraint(name = "uk_asset_asset_tag", columnNames = "asset_tag")
})
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "asset_tag", nullable = false, length = 100)
    private String assetTag;

    @Column(name = "asset_name", nullable = false, length = 200)
    private String assetName;

    @Column(name = "hostname", length = 255)
    private String hostname;

    @Column(name = "vendor", length = 255)
    private String vendor;

    @Column(name = "product", nullable = false, length = 255)
    private String product;

    @Column(name = "version", nullable = false, length = 255)
    private String version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AssetCriticality criticality = AssetCriticality.MEDIUM;

    @Column(name = "internet_exposed", nullable = false)
    private boolean internetExposed = false;

    @Column(name = "environment", length = 50)
    private String environment;

    @Column(name = "owner_team", length = 150)
    private String ownerTeam;

    @Column(name = "asset_status", length = 30)
    private String assetStatus = "ACTIVE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_service_id")
    private BusinessService businessService;
}
