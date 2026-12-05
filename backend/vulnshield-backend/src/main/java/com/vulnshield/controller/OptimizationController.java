package com.vulnshield.controller;

import com.vulnshield.dto.request.OptimizationRequest;
import com.vulnshield.dto.response.OptimizationResponse;
import com.vulnshield.service.OptimizationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/optimization")
public class OptimizationController {
    private final OptimizationService optimizationService;
    public OptimizationController(OptimizationService optimizationService) { this.optimizationService = optimizationService; }

    @PostMapping("/run") @ResponseStatus(HttpStatus.CREATED)
    public OptimizationResponse optimize(@RequestBody OptimizationRequest request) { return optimizationService.optimize(request); }
    @GetMapping("/plans/{planId}") public OptimizationResponse getPlan(@PathVariable Long planId) {
        return optimizationService.getPlan(planId);
    }
}
