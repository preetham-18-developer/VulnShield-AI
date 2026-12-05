package com.vulnshield.controller;

import com.vulnshield.dto.response.DashboardResponse;
import com.vulnshield.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;
    public DashboardController(DashboardService dashboardService) { this.dashboardService = dashboardService; }
    @GetMapping("/summary") public DashboardResponse getSummary() { return dashboardService.getSummary(); }
}
