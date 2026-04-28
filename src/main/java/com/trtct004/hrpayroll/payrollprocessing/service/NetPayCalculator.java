package com.trtct004.hrpayroll.payrollprocessing.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TRC-041: Net Pay Calculator
 * ALG-013: Net Pay Calculation
 *
 * BR-153: Total FICA = SS Tax + Medicare Tax
 * BR-154: Net Pay = Gross − Federal Tax − State Tax − FICA − Total Deductions
 * BR-155: Floor to zero if net pay is negative; log error
 *
 * All financial calculations use BigDecimal with HALF_UP rounding.
 */
@Service
public class NetPayCalculator {

    /**
     * ALG-013: Calculate net pay for a pay period.
     *
     * @param grossPay        gross pay for the period
     * @param federalTax      federal income tax this period
     * @param stateTax        state income tax this period
     * @param ssTax           social security tax this period
     * @param medicareTax     Medicare tax this period
     * @param totalDeductions total voluntary deductions this period
     * @return NetPayResult containing totalFica, netPay, and a flag indicating if floor was applied
     */
    public NetPayResult calculateNetPay(
            BigDecimal grossPay,
            BigDecimal federalTax,
            BigDecimal stateTax,
            BigDecimal ssTax,
            BigDecimal medicareTax,
            BigDecimal totalDeductions) {

        // BR-153: Total FICA = SS Tax + Medicare Tax
        BigDecimal totalFica = ssTax.add(medicareTax).setScale(2, RoundingMode.HALF_UP);

        // BR-154: Net Pay pre-floor
        BigDecimal netPayPreFloor = grossPay
                .subtract(federalTax)
                .subtract(stateTax)
                .subtract(totalFica)
                .subtract(totalDeductions)
                .setScale(2, RoundingMode.HALF_UP);

        // BR-155: Floor negative net pay to zero
        if (netPayPreFloor.compareTo(BigDecimal.ZERO) < 0) {
            return new NetPayResult(totalFica, BigDecimal.ZERO, true);
        }

        return new NetPayResult(totalFica, netPayPreFloor, false);
    }

    /**
     * Result of net pay calculation.
     *
     * @param totalFica       combined SS + Medicare tax
     * @param netPay          final net pay (floored to 0 if calculated negative)
     * @param netPayWasNegative true if the floor was applied (BR-155 error condition)
     */
    public record NetPayResult(BigDecimal totalFica, BigDecimal netPay, boolean netPayWasNegative) {}
}
