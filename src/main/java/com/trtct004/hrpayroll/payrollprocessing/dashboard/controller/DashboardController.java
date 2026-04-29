package com.trtct004.hrpayroll.payrollprocessing.dashboard.controller;

import com.trtct004.hrpayroll.payrollprocessing.dashboard.dto.DashboardSummaryDto;
import com.trtct004.hrpayroll.payrollprocessing.dashboard.service.PayrollDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * FR-P01: Dashboard Controller.
 * Provides aggregated payroll dashboard data for the UI.
 */
@RestController
@RequestMapping("/api/payroll/dashboard")
@CrossOrigin(origins = "*")
@Tag(name = "Dashboard", description = "Payroll dashboard summary and KPIs")
public class DashboardController {

    private final PayrollDashboardService dashboardService;

    public DashboardController(PayrollDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Get dashboard summary", description = "Returns full payroll dashboard with KPIs, department costs, timecard breakdown, and recent errors")
    public ResponseEntity<DashboardSummaryDto> getDashboardSummary() {
        DashboardSummaryDto summary = dashboardService.getDashboardSummary();
        return ResponseEntity.ok(summary);
    }
}
