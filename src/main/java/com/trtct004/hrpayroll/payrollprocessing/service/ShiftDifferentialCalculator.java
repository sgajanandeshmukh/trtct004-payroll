package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.DepartmentCode;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TRC-035, TRC-055: Shift Differential Calculator
 * ALG-007: Shift Differential Calculation — Department Code Branching
 * DT-017: Shift Differential by Department Code
 *
 * BR-115: Manufacturing (dept starts 'M') → regular pay × 0.10 (HV-046, HV-048)
 * BR-116: Warehouse (dept starts 'W') → regular pay × 0.15 (HV-047, HV-049)
 * BR-117: All other departments → 0.00
 *
 * SME-REQUIRED: CRITICAL — confirm all manufacturing departments start with 'M'
 * and all warehouse departments start with 'W'. (HV-048, HV-049)
 *
 * All financial calculations use BigDecimal with HALF_UP rounding.
 */
@Service
public class ShiftDifferentialCalculator {

    /**
     * ALG-007: Calculate shift differential based on department code.
     *
     * @param regularPay  regular pay amount (already computed in ALG-004 step 1)
     * @param deptCode    employee department code (first char determines classification)
     * @return shift differential amount (BigDecimal, 2 decimal places)
     */
    public BigDecimal calculateShiftDifferential(BigDecimal regularPay, String deptCode) {
        BigDecimal rate = resolveShiftRate(deptCode);
        if (rate.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return regularPay
                .multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Resolve the shift differential rate for the given department code.
     * DT-017: shift differential rate selection by first character of dept code.
     *
     * @param deptCode the employee's department code
     * @return 0.10 for Manufacturing, 0.15 for Warehouse, 0.00 for all others
     */
    public BigDecimal resolveShiftRate(String deptCode) {
        DepartmentCode dept = DepartmentCode.fromDeptCodePrefix(deptCode);
        return switch (dept) {
            // BR-115: Manufacturing 10% (HV-046, HV-048)
            case MANUFACTURING -> PayrollConstants.SHIFT_DIFF_MANUFACTURING;
            // BR-116: Warehouse 15% (HV-047, HV-049)
            case WAREHOUSE -> PayrollConstants.SHIFT_DIFF_WAREHOUSE;
            // BR-117: All other departments — no differential
            default -> BigDecimal.ZERO;
        };
    }
}
