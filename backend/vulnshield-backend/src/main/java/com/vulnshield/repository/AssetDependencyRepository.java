package com.vulnshield.repository;

import com.vulnshield.entity.AssetDependency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssetDependencyRepository extends JpaRepository<AssetDependency, Long> {

    List<AssetDependency> findByAsset_Id(Long assetId);

    List<AssetDependency> findByDependsOnAsset_Id(Long dependsOnAssetId);

    boolean existsByAsset_IdAndDependsOnAsset_Id(Long assetId, Long dependsOnAssetId);
}
