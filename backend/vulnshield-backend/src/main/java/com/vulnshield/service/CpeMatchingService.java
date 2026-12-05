package com.vulnshield.service;

import com.vulnshield.entity.Asset;
import com.vulnshield.entity.CpeMatch;
import com.vulnshield.entity.FindingStatus;
import com.vulnshield.entity.VulnerabilityFinding;
import com.vulnshield.repository.AssetRepository;
import com.vulnshield.repository.CpeMatchRepository;
import com.vulnshield.repository.FindingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CpeMatchingService {
    private final AssetRepository assetRepository;
    private final CpeMatchRepository cpeMatchRepository;
    private final FindingRepository findingRepository;
    private final VersionMatchingService versionMatchingService;

    public CpeMatchingService(AssetRepository assetRepository, CpeMatchRepository cpeMatchRepository,
                              FindingRepository findingRepository, VersionMatchingService versionMatchingService) {
        this.assetRepository = assetRepository;
        this.cpeMatchRepository = cpeMatchRepository;
        this.findingRepository = findingRepository;
        this.versionMatchingService = versionMatchingService;
    }

    @Transactional
    public int runMatching() {
        int created = 0;
        for (Asset asset : assetRepository.findAll()) {
            if (asset.getVendor() == null || asset.getProduct() == null) continue;
            List<CpeMatch> candidates = cpeMatchRepository.findByVendorIgnoreCaseAndProductIgnoreCase(
                    asset.getVendor(), asset.getProduct());
            for (CpeMatch candidate : candidates) {
                if (!candidate.isVulnerable() || candidate.getVulnerability() == null) continue;
                if (!versionMatchingService.isAffectedVersion(candidate, asset.getVersion())) continue;
                Long vulnerabilityId = candidate.getVulnerability().getId();
                if (findingRepository.existsByAsset_IdAndVulnerability_Id(asset.getId(), vulnerabilityId)) continue;

                VulnerabilityFinding finding = new VulnerabilityFinding();
                finding.setAsset(asset);
                finding.setVulnerability(candidate.getVulnerability());
                finding.setStatus(FindingStatus.OPEN);
                finding.setMatchConfidence("VERSION_MATCH");
                finding.setMatchEvidence("Vendor/product matched CPE record; installed version "
                        + asset.getVersion() + " satisfied the stored CPE version rule.");
                finding.setFirstDetectedAt(Instant.now());
                finding.setLastDetectedAt(Instant.now());
                findingRepository.save(finding);
                created++;
            }
        }
        return created;
    }
}
