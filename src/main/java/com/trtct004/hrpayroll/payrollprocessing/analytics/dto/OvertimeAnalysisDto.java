package com.trtct004.hrpayroll.payrollprocessing.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * FR-P05: Overtime analysis data aggregated by department.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OvertimeAnalysisDto {

    private String department;
    private BigDecimal totalOvertimeHours;
    private BigDecimal totalOvertimeCost;
    private int employeeCount;
}
