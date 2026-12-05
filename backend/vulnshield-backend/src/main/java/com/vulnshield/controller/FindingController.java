package com.vulnshield.controller;

import com.vulnshield.entity.FindingStatus;
import com.vulnshield.entity.VulnerabilityFinding;
import com.vulnshield.repository.FindingRepository;
import com.vulnshield.service.CpeMatchingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/findings")
public class FindingController {
    private final FindingRepository findingRepository;
    private final CpeMatchingService cpeMatchingService;

    public FindingController(FindingRepository findingRepository, CpeMatchingService cpeMatchingService) {
        this.findingRepository = findingRepository; this.cpeMatchingService = cpeMatchingService;
    }

    @GetMapping public List<VulnerabilityFinding> getAll() { return findingRepository.findAll(); }
    @GetMapping("/asset/{assetId}") public List<VulnerabilityFinding> getByAsset(@PathVariable Long assetId) {
        return findingRepository.findByAsset_Id(assetId);
    }
    @GetMapping("/status/{status}") public List<VulnerabilityFinding> getByStatus(@PathVariable FindingStatus status) {
        return findingRepository.findByStatus(status);
    }
    @PostMapping("/matching/run") @ResponseStatus(HttpStatus.OK)
    public Map<String, Integer> runMatching() {
        return Map.of("createdFindings", cpeMatchingService.runMatching());
    }
}
