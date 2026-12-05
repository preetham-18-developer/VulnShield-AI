package com.vulnshield.service;

import com.vulnshield.dto.request.RiskCalculationRequest;
import com.vulnshield.dto.response.RiskAssessmentResponse;
import com.vulnshield.entity.*;
import com.vulnshield.repository.FindingRepository;
import com.vulnshield.repository.RiskAssessmentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class RiskScoringService {
    private static final String CALCULATION_VERSION = "VULNSHIELD-RISK-1.0";
    private static final BigDecimal FOUR = BigDecimal.valueOf(4);
    private static final BigDecimal TWENTY = BigDecimal.valueOf(20);
    private final FindingRepository findingRepository;
    private final RiskAssessmentRepository riskAssessmentRepository;

    public RiskScoringService(FindingRepository findingRepository,
                              RiskAssessmentRepository riskAssessmentRepository) {
        this.findingRepository = findingRepository;
        this.riskAssessmentRepository = riskAssessmentRepository;
    }

    @Transactional
    public List<RiskAssessmentResponse> calculate(RiskCalculationRequest request) {
        List<VulnerabilityFinding> findings;
        if (request == null || request.findingIds() == null || request.findingIds().isEmpty()) {
            findings = findingRepository.findAll();
        } else {
            findings = findingRepository.findAllById(request.findingIds());
        }
        List<RiskAssessmentResponse> results = new ArrayList<>();
        for (VulnerabilityFinding finding : findings) {
            RiskAssessment assessment = calculateOne(finding);
            results.add(toResponse(assessment));
        }
        return results;
    }

    @Transactional
    public RiskAssessment calculateOne(VulnerabilityFinding finding) {
        Vulnerability vulnerability = finding.getVulnerability();
        Asset asset = finding.getAsset();
        boolean complete = vulnerability.getCvssScore() != null && vulnerability.getEpssProbability() != null;
        List<String> missing = new ArrayList<>();
        if (vulnerability.getCvssScore() == null) missing.add("CVSS score unavailable");
        if (vulnerability.getEpssProbability() == null) missing.add("EPSS probability unavailable");

        BigDecimal cvssPoints = vulnerability.getCvssScore() == null
                ? BigDecimal.ZERO : vulnerability.getCvssScore().multiply(FOUR);
        BigDecimal epssPoints = vulnerability.getEpssProbability() == null
                ? BigDecimal.ZERO : vulnerability.getEpssProbability().multiply(TWENTY);
        BigDecimal kevPoints = vulnerability.isKevListed() ? BigDecimal.valueOf(25) : BigDecimal.ZERO;
        BigDecimal assetPoints = assetCriticalityPoints(asset.getCriticality());
        BigDecimal exposurePoints = asset.isInternetExposed() ? BigDecimal.valueOf(5) : BigDecimal.ZERO;
        BigDecimal total = cvssPoints.add(epssPoints).add(kevPoints).add(assetPoints).add(exposurePoints)
                .min(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP);

        RiskAssessment assessment = new RiskAssessment();
        assessment.setFinding(finding);
        assessment.setCvssPoints(cvssPoints.setScale(2, RoundingMode.HALF_UP));
        assessment.setEpssPoints(epssPoints.setScale(2, RoundingMode.HALF_UP));
        assessment.setKevPoints(kevPoints);
        assessment.setAssetCriticalityPoints(assetPoints);
        assessment.setInternetExposurePoints(exposurePoints);
        assessment.setTotalScore(total);
        assessment.setScoreComplete(complete);
        assessment.setMissingDataNotes(missing.isEmpty() ? null : String.join("; ", missing));
        assessment.setPriority(complete ? priorityFor(total) : RiskPriority.INCOMPLETE);
        assessment.setCalculationVersion(CALCULATION_VERSION);
        assessment.setAssessedAt(Instant.now());
        return riskAssessmentRepository.save(assessment);
    }

    @Transactional(readOnly = true)
    public RiskAssessmentResponse getLatestForFinding(Long findingId) {
        RiskAssessment assessment = riskAssessmentRepository.findTopByFinding_IdOrderByAssessedAtDesc(findingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Risk assessment not found for finding: " + findingId));
        return toResponse(assessment);
    }

    @Transactional(readOnly = true)
    public List<RiskAssessmentResponse> getByPriority(RiskPriority priority) {
        return riskAssessmentRepository.findByPriorityOrderByTotalScoreDesc(priority)
                .stream().map(this::toResponse).toList();
    }

    private BigDecimal assetCriticalityPoints(AssetCriticality criticality) {
        if (criticality == null) return BigDecimal.ZERO;
        return switch (criticality) {
            case LOW -> BigDecimal.ZERO;
            case MEDIUM -> BigDecimal.valueOf(3);
            case HIGH -> BigDecimal.valueOf(7);
            case CRITICAL -> BigDecimal.TEN;
        };
    }

    private RiskPriority priorityFor(BigDecimal score) {
        if (score.compareTo(BigDecimal.valueOf(80)) >= 0) return RiskPriority.CRITICAL;
        if (score.compareTo(BigDecimal.valueOf(60)) >= 0) return RiskPriority.HIGH;
        if (score.compareTo(BigDecimal.valueOf(40)) >= 0) return RiskPriority.MEDIUM;
        return RiskPriority.LOW;
    }

    private RiskAssessmentResponse toResponse(RiskAssessment r) {
        return new RiskAssessmentResponse(r.getId(), r.getFinding().getId(),
                r.getFinding().getVulnerability().getCveId(), r.getCvssPoints(), r.getEpssPoints(),
                r.getKevPoints(), r.getAssetCriticalityPoints(), r.getInternetExposurePoints(),
                r.getTotalScore(), r.getPriority(), r.isScoreComplete(), r.getMissingDataNotes(),
                r.getCalculationVersion(), r.getAssessedAt());
    }
}
