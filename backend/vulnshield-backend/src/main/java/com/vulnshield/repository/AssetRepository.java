package com.vulnshield.repository;

import com.vulnshield.entity.Asset;
import com.vulnshield.entity.AssetCriticality;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AssetRepository
        extends JpaRepository<Asset, Long> {

    Optional<Asset> findByAssetTag(String assetTag);

    boolean existsByAssetTag(String assetTag);

    List<Asset> findByCriticality(AssetCriticality criticality);

    List<Asset> findByInternetExposedTrue();

    List<Asset> findByBusinessService_Id(Long businessServiceId);

    List<Asset> findByVendorIgnoreCaseAndProductIgnoreCase(
            String vendor, String product);
}