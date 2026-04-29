package com.trtct004.hrpayroll.payrollprocessing.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * FR-P05: Error rate data aggregated by date with program breakdown.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorRateDto {

    private String period;
    private int totalErrors;
    private Map<String, Integer> byProgram;
}
