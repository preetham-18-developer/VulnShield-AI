package com.vulnshield.service;

import com.vulnshield.dto.request.AssetRequest;
import com.vulnshield.dto.response.AssetResponse;
import com.vulnshield.entity.Asset;
import com.vulnshield.entity.BusinessService;
import com.vulnshield.repository.AssetRepository;
import com.vulnshield.repository.BusinessServiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class AssetService {
    private final AssetRepository assetRepository;
    private final BusinessServiceRepository businessServiceRepository;

    public AssetService(AssetRepository assetRepository, BusinessServiceRepository businessServiceRepository) {
        this.assetRepository = assetRepository;
        this.businessServiceRepository = businessServiceRepository;
    }

    public AssetResponse create(AssetRequest request) {
        if (request.assetTag() == null || request.assetTag().isBlank()
                || request.assetName() == null || request.assetName().isBlank()
                || request.product() == null || request.product().isBlank()
                || request.version() == null || request.version().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "assetTag, assetName, product and version are required");
        }
        if (assetRepository.existsByAssetTag(request.assetTag())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Asset tag already exists");
        }
        Asset asset = new Asset();
        applyRequest(asset, request);
        asset.setAssetStatus("ACTIVE");
        return toResponse(assetRepository.save(asset));
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> getAll() {
        return assetRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AssetResponse getById(Long id) {
        return toResponse(findAsset(id));
    }

    public AssetResponse update(Long id, AssetRequest request) {
        Asset asset = findAsset(id);
        if (request.assetTag() != null && !request.assetTag().equals(asset.getAssetTag())
                && assetRepository.existsByAssetTag(request.assetTag())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Asset tag already exists");
        }
        applyRequest(asset, request);
        return toResponse(assetRepository.save(asset));
    }

    public void delete(Long id) {
        Asset asset = findAsset(id);
        assetRepository.delete(asset);
    }

    private Asset findAsset(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asset not found: " + id));
    }

    private void applyRequest(Asset asset, AssetRequest request) {
        asset.setAssetTag(request.assetTag());
        asset.setAssetName(request.assetName());
        asset.setHostname(request.hostname());
        asset.setVendor(request.vendor());
        asset.setProduct(request.product());
        asset.setVersion(request.version());
        if (request.criticality() != null) asset.setCriticality(request.criticality());
        asset.setInternetExposed(request.internetExposed());
        asset.setEnvironment(request.environment());
        asset.setOwnerTeam(request.ownerTeam());
        if (request.businessServiceId() == null) {
            asset.setBusinessService(null);
        } else {
            BusinessService businessService = businessServiceRepository.findById(request.businessServiceId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Business service not found: " + request.businessServiceId()));
            asset.setBusinessService(businessService);
        }
    }

    private AssetResponse toResponse(Asset asset) {
        Long serviceId = asset.getBusinessService() == null ? null : asset.getBusinessService().getId();
        String serviceName = asset.getBusinessService() == null ? null : asset.getBusinessService().getServiceName();
        return new AssetResponse(asset.getId(), asset.getAssetTag(), asset.getAssetName(), asset.getHostname(),
                asset.getVendor(), asset.getProduct(), asset.getVersion(), asset.getCriticality(),
                asset.isInternetExposed(), asset.getEnvironment(), asset.getOwnerTeam(),
                asset.getAssetStatus(), serviceId, serviceName);
    }
}
