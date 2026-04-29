package com.trtct004.hrpayroll.payrollprocessing.analytics.controller;

import com.trtct004.hrpayroll.payrollprocessing.analytics.dto.DepartmentComparisonDto;
import com.trtct004.hrpayroll.payrollprocessing.analytics.dto.ErrorRateDto;
import com.trtct004.hrpayroll.payrollprocessing.analytics.dto.LaborCostTrendDto;
import com.trtct004.hrpayroll.payrollprocessing.analytics.dto.OvertimeAnalysisDto;
import com.trtct004.hrpayroll.payrollprocessing.analytics.service.PayrollAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * FR-P05: Analytics Controller.
 * Provides labor cost trends, department comparisons, overtime analysis,
 * error rates, and CSV export endpoints.
 */
@RestController
@RequestMapping("/api/payroll/analytics")
@CrossOrigin(origins = "*")
@Tag(name = "Analytics & Reporting", description = "Payroll analytics, trends, and data export")
public class AnalyticsController {

    private final PayrollAnalyticsService analyticsService;

    public AnalyticsController(PayrollAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/labor-costs")

    @Operation(summary = "Get labor cost trends", description = "Returns labor costs grouped by pay period from all POSTED pay headers")
    public ResponseEntity<List<LaborCostTrendDto>> getLaborCostTrends() {
        List<LaborCostTrendDto> trends = analyticsService.getLaborCostTrends();
        return ResponseEntity.ok(trends);
    }

    @GetMapping("/departments")

    @Operation(summary = "Get department comparison", description = "Returns department-level cost comparison. If periodEnd is omitted, aggregates across all periods.")
    public ResponseEntity<List<DepartmentComparisonDto>> getDepartmentComparison(
            @RequestParam(value = "periodEnd", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        List<DepartmentComparisonDto> comparison = analyticsService.getDepartmentComparison(periodEnd);
        return ResponseEntity.ok(comparison);
    }

    @GetMapping("/overtime")

    @Operation(summary = "Get overtime analysis", description = "Returns overtime hours and costs aggregated by department")
    public ResponseEntity<List<OvertimeAnalysisDto>> getOvertimeAnalysis() {
        List<OvertimeAnalysisDto> analysis = analyticsService.getOvertimeAnalysis();
        return ResponseEntity.ok(analysis);
    }

    @GetMapping("/error-rates")

    @Operation(summary = "Get error rates", description = "Returns error counts grouped by date with program breakdown")
    public ResponseEntity<List<ErrorRateDto>> getErrorRates() {
        List<ErrorRateDto> errorRates = analyticsService.getErrorRates();
        return ResponseEntity.ok(errorRates);
    }

    @GetMapping("/export/csv")

    @Operation(summary = "Export payroll data as CSV", description = "Returns all pay headers for a period as a downloadable CSV file")
    public ResponseEntity<String> exportPayrollCsv(
            @RequestParam("periodEnd") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEnd) {
        String csv = analyticsService.exportPayrollCsv(periodEnd);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=payroll_" + periodEnd + ".csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
