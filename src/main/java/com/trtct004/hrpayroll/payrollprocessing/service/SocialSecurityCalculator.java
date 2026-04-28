package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TRC-039, TRC-057: Social Security Calculator
 * ALG-011: Social Security Tax with Wage Base Cap
 * DT-019: Social Security Tax by Year-to-Date Gross Position
 *
 * BR-147: Full SS tax when under wage base (HV-058, HV-059, REG-010, REG-011)
 * BR-148: Cap adjustment when this period crosses the wage base (REG-011)
 * BR-149: Zero SS tax when wage base already reached
 *
 * SME-REQUIRED: SS rate and wage base require annual review (REG-010, REG-011).
 * All financial calculations use BigDecimal with HALF_UP rounding.
 */
@Service
public class SocialSecurityCalculator {

    /**
     * ALG-011: Calculate Social Security tax for a pay period.
     * DT-019: Three-case evaluation based on YTD position relative to wage base.
     *
     * @param grossPay   gross pay for the current period
     * @param ytdGross   employee's year-to-date gross (before this period)
     * @return Social Security tax amount (BigDecimal, 2 decimal places)
     */
    public BigDecimal calculateSocialSecurity(BigDecimal grossPay, BigDecimal ytdGross) {
        return applyWageBaseCeiling(grossPay, ytdGross);
    }

    /**
     * Apply the Social Security annual wage base ceiling.
     * ALG-011 steps 1–4.
     *
     * @param grossPay  gross pay for the current period
     * @param ytdGross  year-to-date gross before this period
     * @return Social Security tax amount
     */
    public BigDecimal applyWageBaseCeiling(BigDecimal grossPay, BigDecimal ytdGross) {
        BigDecimal wageBase = PayrollConstants.SS_WAGE_BASE;
        BigDecimal ssRate = PayrollConstants.SS_RATE;

        // Step 1: BR-149 — Wage base already reached
        if (ytdGross.compareTo(wageBase) >= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal projectedYtd = ytdGross.add(grossPay);

        // Step 2: BR-147 — Under wage base, no crossing
        if (projectedYtd.compareTo(wageBase) <= 0) {
            return grossPay.multiply(ssRate).setScale(2, RoundingMode.HALF_UP);
        }

        // Step 3: BR-148 — Crossing the wage base this period
        BigDecimal eligibleWages = wageBase.subtract(ytdGross);
        return eligibleWages.multiply(ssRate).setScale(2, RoundingMode.HALF_UP);
    }
}
