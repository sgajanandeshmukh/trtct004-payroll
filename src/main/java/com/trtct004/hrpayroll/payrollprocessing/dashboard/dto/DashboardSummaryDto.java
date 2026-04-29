package com.trtct004.hrpayroll.payrollprocessing.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * FR-P01: Dashboard Summary DTO.
 * Aggregates all payroll dashboard metrics into a single response payload.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryDto {

    private int activeEmployeeCount;
    private int totalEmployeeCount;
    private Map<String, Long> timecardStatusBreakdown;
    private KpiDto kpis;
    private List<DepartmentCostDto> departmentCosts;
    private List<Map<String, Object>> recentErrors;
    private int healthScore;
    private String lastRunDate;
    private String lastRunStatus;

    /**
     * Key Performance Indicators — financial totals across all POSTED pay headers.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KpiDto {
        private BigDecimal totalGrossPay;
        private BigDecimal totalNetPay;
        private BigDecimal totalTax;
        private BigDecimal totalDeductions;
    }

    /**
     * Department-level cost breakdown from POSTED pay headers.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentCostDto {
        private String department;
        private BigDecimal grossPay;
        private BigDecimal netPay;
        private int headcount;
    }
}
