package com.trtct004.hrpayroll.payrollprocessing.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TRC-036: Deduction Cap Calculator
 * ALG-008: Voluntary Deduction Calculation — Type and Annual Cap Evaluation
 * DT-018: Voluntary Deduction Processing (Deduction Type x Annual Cap Status)
 *
 * BR-121: Calculate remaining capacity = annual max − YTD deducted
 * BR-122: Remaining ≤ 0 → deduction = 0.00 (cap already reached)
 * BR-123: Calculated amount > remaining → deduction = remaining (cap exactly reached this period)
 * BR-124: Calculated amount ≤ remaining → deduction = calculated (full amount, cap not reached)
 *
 * All financial calculations use BigDecimal with HALF_UP rounding to 2 decimal places.
 */
@Service
public class DeductionCapCalculator {

    /**
     * ALG-008: Apply deduction cap check and return the final deduction amount.
     *
     * @param baseDeductionAmount the calculated deduction (flat or percentage)
     * @param annualMaximum       the annual cap (null or zero = no cap)
     * @param ytdDeducted         year-to-date amount already deducted
     * @return finalized deduction amount for this period
     */
    public BigDecimal applyDeductionCap(
            BigDecimal baseDeductionAmount,
            BigDecimal annualMaximum,
            BigDecimal ytdDeducted) {

        // No annual maximum configured → take full base amount
        if (annualMaximum == null || annualMaximum.compareTo(BigDecimal.ZERO) <= 0) {
            return baseDeductionAmount.setScale(2, RoundingMode.HALF_UP);
        }

        // BR-121: Calculate remaining capacity
        BigDecimal remaining = annualMaximum.subtract(ytdDeducted != null ? ytdDeducted : BigDecimal.ZERO);

        // BR-122: Cap already reached — no deduction this period
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // BR-123: Calculated amount exceeds remaining → take only remaining
        if (baseDeductionAmount.compareTo(remaining) > 0) {
            return remaining.setScale(2, RoundingMode.HALF_UP);
        }

        // BR-124: Full calculated deduction — cap is not a binding constraint this period
        return baseDeductionAmount.setScale(2, RoundingMode.HALF_UP);
    }
}
