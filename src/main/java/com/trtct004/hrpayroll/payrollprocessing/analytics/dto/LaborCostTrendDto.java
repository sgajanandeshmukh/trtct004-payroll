package com.trtct004.hrpayroll.payrollprocessing.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * FR-P05: Labor cost trend data for a single pay period.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LaborCostTrendDto {

    private String period;
    private BigDecimal totalGrossPay;
    private BigDecimal totalNetPay;
    private BigDecimal totalTax;
    private int employeeCount;
}
