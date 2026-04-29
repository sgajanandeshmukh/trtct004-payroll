package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.*;
import com.trtct004.hrpayroll.payrollprocessing.repository.*;
import com.trtct004.hrpayroll.payrollprocessing.taxconfig.service.TaxConfigService;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * TRC-013, TRC-027, TRC-056, TRC-065, TRC-106: Tax Withholding Service
 * PAYTAX — Step 3 of payroll processing cycle.
 * ALG-009 to ALG-013: Federal tax, state tax, SS, Medicare, net pay.
 * BR-131 to BR-157, DT-019 to DT-022, REG-010 to REG-017.
 *
 * FR-P03: Now uses TaxConfigService for dynamic tax configuration lookups.
 * The effective date (asOfDate) is derived from the pay period end date.
 */
@Service
public class TaxWithholdingService {

    private final EmployeeRepository employeeRepository;
    private final PayHeaderRepository payHeaderRepository;
    private final PayrollErrorRepository payrollErrorRepository;
    private final FederalTaxCalculator federalTaxCalculator;
    private final StateTaxCalculator stateTaxCalculator;
    private final SocialSecurityCalculator socialSecurityCalculator;
    private final MedicareCalculator medicareCalculator;
    private final NetPayCalculator netPayCalculator;
    private final TaxConfigService taxConfigService;

    public TaxWithholdingService(
            EmployeeRepository employeeRepository,
            PayHeaderRepository payHeaderRepository,
            PayrollErrorRepository payrollErrorRepository,
            FederalTaxCalculator federalTaxCalculator,
            StateTaxCalculator stateTaxCalculator,
            SocialSecurityCalculator socialSecurityCalculator,
            MedicareCalculator medicareCalculator,
            NetPayCalculator netPayCalculator,
            TaxConfigService taxConfigService) {
        this.employeeRepository = employeeRepository;
        this.payHeaderRepository = payHeaderRepository;
        this.payrollErrorRepository = payrollErrorRepository;
        this.federalTaxCalculator = federalTaxCalculator;
        this.stateTaxCalculator = stateTaxCalculator;
        this.socialSecurityCalculator = socialSecurityCalculator;
        this.medicareCalculator = medicareCalculator;
        this.netPayCalculator = netPayCalculator;
        this.taxConfigService = taxConfigService;
    }

    /**
     * Calculate all taxes for a pay period.
     * BR-131 to BR-157: full tax computation cycle.
     *
     * @param payPeriodEndDate the pay period being processed
     * @return error count (T001 + net-pay-negative errors); zero = clean run (BR-157)
     */
    @Transactional
    public int calculateAllTaxes(LocalDate payPeriodEndDate) {
        // FR-P03: Derive effective date from pay period end date (or today if null)
        LocalDate asOfDate = (payPeriodEndDate != null) ? payPeriodEndDate : LocalDate.now();

        List<PayHeaderEntity> calculatedHeaders = (payPeriodEndDate != null)
                ? payHeaderRepository.findByPayPeriodEndDateAndStatusOrderByDepartment(
                        payPeriodEndDate, PayHeaderStatus.CALCULATED)
                : payHeaderRepository.findByStatusOrderByDepartment(PayHeaderStatus.CALCULATED);

        int errorCount = 0;

        for (PayHeaderEntity payHeader : calculatedHeaders) {
            // BR-131: Skip Non-Calculated Pay Headers (already filtered)

            // BR-132: Employee Lookup for Tax Calculation
            var empOpt = employeeRepository.findById(payHeader.getEmployeeId());
            if (empOpt.isEmpty()) {
                // BR-133: Error on Employee Not Found (T001)
                writeError(payHeader.getEmployeeId(), PayrollConstants.TAX_ERROR_EMP_NOT_FOUND,
                        "Employee not found during tax calc", payPeriodEndDate);
                errorCount++;
                continue;
            }

            EmployeeYTDEntity emp = empOpt.get();
            int payPeriods = selectTaxBracket(emp.getPayFrequency(), asOfDate);
            BigDecimal grossPay = payHeader.getGrossPay();

            // ALG-009: Federal Tax
            BigDecimal federalTax = federalTaxCalculator.calculateFederalTax(
                    grossPay, payPeriods,
                    emp.getFederalExemptions() != null ? emp.getFederalExemptions() : 0,
                    emp.getFederalFilingStatus(),
                    asOfDate);

            // ALG-010: State Tax
            BigDecimal stateTax = stateTaxCalculator.calculateStateTax(
                    grossPay, payPeriods,
                    emp.getStateExemptions() != null ? emp.getStateExemptions() : 0,
                    emp.getStateFilingStatus(),
                    asOfDate);

            // ALG-011: Social Security (BR-147/148/149)
            BigDecimal ssTax = socialSecurityCalculator.calculateSocialSecurity(
                    grossPay, emp.getYtdGrossPay(), asOfDate);

            // ALG-012: Medicare (BR-150/151/152)
            BigDecimal medicareTax = medicareCalculator.calculateMedicareTax(
                    grossPay, emp.getYtdGrossPay(), asOfDate);

            // ALG-013: Net Pay (BR-153/154/155)
            NetPayCalculator.NetPayResult netResult = netPayCalculator.calculateNetPay(
                    grossPay, federalTax, stateTax, ssTax, medicareTax,
                    payHeader.getTotalDeductions());

            // BR-155: Net pay negative — floor to zero, log error
            if (netResult.netPayWasNegative()) {
                writeError(payHeader.getEmployeeId(), "TXNEG",
                        PayrollConstants.NET_PAY_NEGATIVE_MSG, payPeriodEndDate);
                errorCount++;
            }

            // BR-156: Update Pay Header with Tax and Net Pay
            payHeader.setFederalTaxWithheld(federalTax);
            payHeader.setStateTaxWithheld(stateTax);
            payHeader.setFicaTaxWithheld(netResult.totalFica());
            payHeader.setNetPay(netResult.netPay());
            payHeaderRepository.save(payHeader);
        }

        return errorCount;
    }

    /**
     * Select tax bracket periods per year based on pay frequency.
     * DT-021: BR-134 (Weekly=52, REG-016) / BR-135 (Bi-Weekly=26, REG-017).
     *
     * Backward-compatible overload — uses PayrollConstants directly.
     */
    public int selectTaxBracket(String payFrequency) {
        return switch (payFrequency) {
            case "W" -> PayrollConstants.PAY_PERIODS_WEEKLY;   // BR-134, REG-016, HV-064
            case "B" -> PayrollConstants.PAY_PERIODS_BIWEEKLY; // BR-135, REG-017, HV-065
            default -> throw new IllegalArgumentException(
                    "Unrecognized pay frequency code: " + payFrequency + " — DT-021 unhandled edge case");
        };
    }

    /**
     * Select tax bracket periods per year based on pay frequency with effective date.
     * DT-021: BR-134 (Weekly=52, REG-016) / BR-135 (Bi-Weekly=26, REG-017).
     *
     * FR-P03: Uses TaxConfigService for dynamic lookup with PayrollConstants fallback.
     */
    public int selectTaxBracket(String payFrequency, LocalDate asOfDate) {
        return switch (payFrequency) {
            case "W" -> taxConfigService.getIntegerConfig("PAY_PERIODS_WEEKLY", asOfDate);
            case "B" -> taxConfigService.getIntegerConfig("PAY_PERIODS_BIWEEKLY", asOfDate);
            default -> throw new IllegalArgumentException(
                    "Unrecognized pay frequency code: " + payFrequency + " — DT-021 unhandled edge case");
        };
    }

    /**
     * Enforce deduction cap — delegated to DeductionCapCalculator (ALG-008).
     */
    public BigDecimal enforceDeductionCap(BigDecimal baseAmount, BigDecimal annualMax, BigDecimal ytdDeducted) {
        if (annualMax == null || annualMax.compareTo(BigDecimal.ZERO) <= 0) {
            return baseAmount;
        }
        BigDecimal remaining = annualMax.subtract(ytdDeducted != null ? ytdDeducted : BigDecimal.ZERO);
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        if (baseAmount.compareTo(remaining) > 0) return remaining;
        return baseAmount;
    }

    /**
     * Derive net pay from gross pay and all withholdings.
     * ALG-013 Step 2.
     */
    public BigDecimal deriveNetPay(BigDecimal grossPay, BigDecimal federalTax, BigDecimal stateTax,
                                   BigDecimal totalFica, BigDecimal totalDeductions) {
        return grossPay.subtract(federalTax).subtract(stateTax)
                .subtract(totalFica).subtract(totalDeductions).max(BigDecimal.ZERO);
    }

    /**
     * Enforce IRS compliance checks.
     * REG-010 to REG-017: verify rates are current.
     */
    public void enforceIRSCompliance() {
        // Delegated to PayrollComplianceConfig and TaxConfigurationService at startup
        // Runtime enforcement is handled by TaxConfigService with PayrollConstants fallback
    }

    private void writeError(String employeeId, String code, String description, LocalDate date) {
        payrollErrorRepository.save(PayrollErrorEntity.builder()
                .employeeId(employeeId)
                .programName("PAYTAX")
                .errorCode(code)
                .errorDescription(description)
                .errorDate(date)
                .errorTime(LocalTime.now())
                .build());
    }
}
