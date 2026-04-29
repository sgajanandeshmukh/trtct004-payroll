package com.trtct004.hrpayroll.payrollprocessing.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * FR-P05: Department comparison data for a specific pay period.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentComparisonDto {

    private String department;
    private BigDecimal grossPay;
    private BigDecimal netPay;
    private BigDecimal totalTax;
    private int headcount;
}
