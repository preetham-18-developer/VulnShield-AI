package com.vulnshield.controller;

import com.vulnshield.dto.request.RiskCalculationRequest;
import com.vulnshield.dto.response.RiskAssessmentResponse;
import com.vulnshield.entity.RiskPriority;
import com.vulnshield.service.RiskScoringService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/risks")
public class RiskController {
    private final RiskScoringService riskScoringService;
    public RiskController(RiskScoringService riskScoringService) { this.riskScoringService = riskScoringService; }

    @PostMapping("/calculate") public List<RiskAssessmentResponse> calculate(@RequestBody(required = false) RiskCalculationRequest request) {
        return riskScoringService.calculate(request);
    }
    @GetMapping("/finding/{findingId}") public RiskAssessmentResponse getLatest(@PathVariable Long findingId) {
        return riskScoringService.getLatestForFinding(findingId);
    }
    @GetMapping("/priority/{priority}") public List<RiskAssessmentResponse> getByPriority(@PathVariable RiskPriority priority) {
        return riskScoringService.getByPriority(priority);
    }
}
