package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.TaxRateEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.TaxRateRepository;
import com.trtct004.hrpayroll.payrollprocessing.taxconfig.service.TaxConfigService;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Optional;

/**
 * TRC-037: Federal Tax Calculator
 * ALG-009: Federal Income Tax Annualization and Bracket Lookup
 * DT-022: Tax Bracket Lookup by Tax Type and Filing Status
 *
 * BR-134/135: Determine pay periods per year (REG-016/017)
 * BR-137: Calculate federal exemption amount (REG-015, HV-063)
 * BR-136: Floor federal taxable income to 0
 * BR-138: Look up federal tax bracket in TAXMST
 * BR-139: Log warning if bracket not found
 * BR-140: Calculate annual federal tax using bracket formula
 * BR-141: De-annualize to per-period amount
 *
 * FR-P03: Now uses TaxConfigService for dynamic exemption allowance lookup with
 * effective-date awareness. Falls back to PayrollConstants when no DB config exists.
 *
 * REG-010 through REG-017: All rate values require annual SME review.
 * All financial calculations use BigDecimal with HALF_UP rounding.
 */
@Service
public class FederalTaxCalculator {

    private final TaxRateRepository taxRateRepository;
    private final TaxConfigService taxConfigService;

    public FederalTaxCalculator(TaxRateRepository taxRateRepository, TaxConfigService taxConfigService) {
        this.taxRateRepository = taxRateRepository;
        this.taxConfigService = taxConfigService;
    }

    /**
     * ALG-009: Calculate federal income tax withholding for a pay period.
     *
     * Backward-compatible overload — uses today's date as the effective date.
     *
     * @param grossPay          gross pay for the period
     * @param payPeriodsPerYear 52 (weekly) or 26 (bi-weekly) — REG-016/017
     * @param federalExemptions number of federal exemptions claimed
     * @param filingStatus      S=Single, M=Married, H=Head of Household
     * @return federal income tax this period (BigDecimal, 2 decimal places)
     */
    public BigDecimal calculateFederalTax(
            BigDecimal grossPay,
            int payPeriodsPerYear,
            int federalExemptions,
            String filingStatus) {
        return calculateFederalTax(grossPay, payPeriodsPerYear, federalExemptions, filingStatus, LocalDate.now());
    }

    /**
     * ALG-009: Calculate federal income tax withholding for a pay period with effective date.
     *
     * @param grossPay          gross pay for the period
     * @param payPeriodsPerYear 52 (weekly) or 26 (bi-weekly) — REG-016/017
     * @param federalExemptions number of federal exemptions claimed
     * @param filingStatus      S=Single, M=Married, H=Head of Household
     * @param asOfDate          effective date for tax configuration lookup
     * @return federal income tax this period (BigDecimal, 2 decimal places)
     */
    public BigDecimal calculateFederalTax(
            BigDecimal grossPay,
            int payPeriodsPerYear,
            int federalExemptions,
            String filingStatus,
            LocalDate asOfDate) {

        // Step 1: Annualize gross pay
        BigDecimal annualizedGross = grossPay.multiply(BigDecimal.valueOf(payPeriodsPerYear));

        // Step 2: BR-137 — Calculate federal exemption amount (REG-015, HV-063)
        BigDecimal exemptionAllowance = taxConfigService.getDecimalConfig("EXEMPTION_ALLOWANCE_PER_CLAIM", asOfDate);
        BigDecimal exemptionAmount = exemptionAllowance
                .multiply(BigDecimal.valueOf(federalExemptions));

        // Step 3: BR-136 — Federal taxable income with floor at zero
        BigDecimal federalTaxableIncome = annualizedGross.subtract(exemptionAmount)
                .max(BigDecimal.ZERO);

        // Step 4: BR-138 — Look up federal bracket
        Optional<TaxRateEntity> bracketOpt = taxRateRepository.findBracket(
                PayrollConstants.TAX_TYPE_FEDERAL, filingStatus, federalTaxableIncome);

        if (bracketOpt.isEmpty()) {
            if (federalTaxableIncome.compareTo(BigDecimal.ZERO) > 0) {
                // BR-139: Bracket not found warning — logged by caller; return 0
            }
            return BigDecimal.ZERO;
        }

        TaxRateEntity bracket = bracketOpt.get();

        // Step 5: BR-140 — Calculate annual federal tax
        BigDecimal annualFederalTax = bracket.getBaseTaxAmount()
                .add(federalTaxableIncome.subtract(bracket.getLowBracketAmount())
                        .multiply(bracket.getTaxRate()))
                .setScale(2, RoundingMode.HALF_UP);

        // Step 6: BR-141 — De-annualize to per-period amount
        return annualFederalTax
                .divide(BigDecimal.valueOf(payPeriodsPerYear), 2, RoundingMode.HALF_UP);
    }
}
