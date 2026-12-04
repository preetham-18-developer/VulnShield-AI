package com.vulnshield.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "asset_dependencies",
        uniqueConstraints = @UniqueConstraint(name = "uk_asset_dependency",
                columnNames = {"asset_id", "depends_on_asset_id"}))
public class AssetDependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "depends_on_asset_id", nullable = false)
    private Asset dependsOnAsset;

    @Column(name = "dependency_type", length = 50)
    private String dependencyType;

    @Column(columnDefinition = "TEXT")
    private String description;
}
