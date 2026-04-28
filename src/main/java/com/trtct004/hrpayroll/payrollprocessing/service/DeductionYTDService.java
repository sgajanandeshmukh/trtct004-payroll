package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.DeductionEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.DeductionRepository;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * TRC-043, TRC-060: Deduction YTD Service
 * ALG-015: Deduction YTD Update with Annual Cap (UPDDED Subroutine)
 *
 * BR-177: Flat amount deduction calculation
 * BR-178: Percentage deduction calculation
 * BR-179: Annual cap already reached → 0.00
 * BR-180: Amount exceeds remaining → partial deduction
 * BR-181: Amount within limit → full deduction
 * BR-182: Update Deduction Master YTD field
 *
 * REG-020: Deduction YTD reset schedule may differ from payroll tax YTD reset.
 * All financial calculations use BigDecimal with HALF_UP rounding.
 */
@Service
public class DeductionYTDService {

    private final DeductionRepository deductionRepository;
    private final DeductionCapCalculator deductionCapCalculator;

    public DeductionYTDService(
            DeductionRepository deductionRepository,
            DeductionCapCalculator deductionCapCalculator) {
        this.deductionRepository = deductionRepository;
        this.deductionCapCalculator = deductionCapCalculator;
    }

    /**
     * ALG-015: Post deduction YTD for all active deductions for an employee.
     * Called by PAYRPT during payroll posting (BR-182).
     *
     * @param employeeId   the employee identifier
     * @param grossPay     gross pay for the period (used for percentage-type deductions)
     * @return total deductions posted this period
     */
    public BigDecimal postDeductionYTD(String employeeId, BigDecimal grossPay) {
        List<DeductionEntity> activeDeductions = deductionRepository
                .findByEmployeeIdAndActiveIndicator(employeeId, "Y");

        BigDecimal totalDeductions = BigDecimal.ZERO;

        for (DeductionEntity deduction : activeDeductions) {
            BigDecimal baseAmount = assignDeductionBucket(deduction, grossPay);
            BigDecimal finalAmount = deductionCapCalculator.applyDeductionCap(
                    baseAmount, deduction.getAnnualMaximum(), deduction.getYtdDeducted());

            // BR-182: Update Deduction Master YTD field
            deduction.setYtdDeducted(
                    (deduction.getYtdDeducted() != null ? deduction.getYtdDeducted() : BigDecimal.ZERO)
                            .add(finalAmount));
            deductionRepository.save(deduction);

            totalDeductions = totalDeductions.add(finalAmount);
        }

        return totalDeductions.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculate base deduction amount based on deduction type.
     * BR-177: Flat amount (HV-053 'F')
     * BR-178: Percentage of gross pay (HV-054 'P')
     *
     * @param deduction the deduction configuration record
     * @param grossPay  gross pay for the period
     * @return base deduction amount before cap evaluation
     */
    public BigDecimal assignDeductionBucket(DeductionEntity deduction, BigDecimal grossPay) {
        if (PayrollConstants.DEDUCTION_TYPE_FLAT.equals(deduction.getDeductionType())) {
            // BR-177: Flat amount deduction
            return deduction.getDeductionAmountOrPercent().setScale(2, RoundingMode.HALF_UP);
        } else if (PayrollConstants.DEDUCTION_TYPE_PERCENTAGE.equals(deduction.getDeductionType())) {
            // BR-178: Percentage of gross pay
            return grossPay
                    .multiply(deduction.getDeductionAmountOrPercent())
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}
