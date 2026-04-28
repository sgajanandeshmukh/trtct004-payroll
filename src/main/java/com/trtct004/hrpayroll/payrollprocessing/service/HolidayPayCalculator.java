package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.EmployeeType;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TRC-034, TRC-054: Holiday Pay Calculator
 * ALG-006: Holiday Pay Calculation — Employee Type Branching
 * DT-016: Holiday Pay by Employee Type
 *
 * BR-112: Non-contractor with holiday hours > 0 → hours × rate × 2.00 (REG-008, HV-044)
 * BR-113: Contractor OR holiday hours ≤ 0 → hours × rate × 1.00 (HV-045)
 *
 * All financial calculations use BigDecimal with HALF_UP rounding to 2 decimal places.
 */
@Service
public class HolidayPayCalculator {

    /**
     * ALG-006: Calculate holiday pay based on employee type and holiday hours.
     *
     * @param holidayHours  hours worked on designated holidays
     * @param payRate       employee's hourly rate
     * @param employeeType  FULL_TIME, PART_TIME, or CONTRACTOR
     * @return holiday pay amount (BigDecimal, 2 decimal places)
     */
    public BigDecimal calculateHolidayPay(BigDecimal holidayHours, BigDecimal payRate, EmployeeType employeeType) {
        if (holidayHours == null || holidayHours.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal multiplier = resolveHolidayEligibility(employeeType, holidayHours);
        return holidayHours
                .multiply(payRate)
                .multiply(multiplier)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Resolve holiday pay multiplier based on employee type and hours.
     * DT-016: holiday multiplier selection.
     *
     * @param employeeType the employee classification
     * @param holidayHours hours on holiday (must be > 0 to earn premium)
     * @return 2.00 for non-contractors with holiday hours > 0; 1.00 for contractors
     */
    public BigDecimal resolveHolidayEligibility(EmployeeType employeeType, BigDecimal holidayHours) {
        // BR-112: Non-contractor with holiday hours > 0 → double-time premium
        if (EmployeeType.CONTRACTOR != employeeType
                && holidayHours != null
                && holidayHours.compareTo(BigDecimal.ZERO) > 0) {
            return PayrollConstants.HOLIDAY_MULTIPLIER_NON_CONTRACTOR; // HV-044: 2.00
        }
        // BR-113: Contractor OR holiday hours ≤ 0 → straight rate (HV-045: 1.00)
        return PayrollConstants.HOLIDAY_MULTIPLIER_CONTRACTOR;
    }
}
