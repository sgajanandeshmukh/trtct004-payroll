package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.TaxRateEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.TaxRateRepository;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * TRC-038: State Tax Calculator
 * ALG-010: State Income Tax Annualization and Bracket Lookup
 * DT-022: Tax Bracket Lookup by Tax Type and Filing Status
 *
 * BR-142: Calculate state exemption amount (REG-015, HV-063)
 * BR-143: Floor state taxable income to 0
 * BR-144: Look up state tax bracket in TAXMST
 * BR-145: Calculate annual state tax using bracket formula
 * BR-146: De-annualize to per-period amount
 *
 * All financial calculations use BigDecimal with HALF_UP rounding.
 */
@Service
public class StateTaxCalculator {

    private final TaxRateRepository taxRateRepository;

    public StateTaxCalculator(TaxRateRepository taxRateRepository) {
        this.taxRateRepository = taxRateRepository;
    }

    /**
     * ALG-010: Calculate state income tax withholding for a pay period.
     *
     * @param grossPay          gross pay for the period
     * @param payPeriodsPerYear 52 (weekly) or 26 (bi-weekly)
     * @param stateExemptions   number of state exemptions claimed
     * @param stateFilingStatus S=Single, M=Married, H=Head of Household
     * @return state income tax this period (BigDecimal, 2 decimal places)
     */
    public BigDecimal calculateStateTax(
            BigDecimal grossPay,
            int payPeriodsPerYear,
            int stateExemptions,
            String stateFilingStatus) {

        // Step 1: Annualize gross pay
        BigDecimal annualizedGross = grossPay.multiply(BigDecimal.valueOf(payPeriodsPerYear));

        // Step 2: BR-142 — Calculate state exemption amount (REG-015, HV-063)
        BigDecimal exemptionAmount = PayrollConstants.EXEMPTION_ALLOWANCE_PER_CLAIM
                .multiply(BigDecimal.valueOf(stateExemptions));

        // Step 3: BR-143 — State taxable income with floor at zero
        BigDecimal stateTaxableIncome = annualizedGross.subtract(exemptionAmount)
                .max(BigDecimal.ZERO);

        // Step 4: BR-144 — Look up state bracket
        Optional<TaxRateEntity> bracketOpt = taxRateRepository.findBracket(
                PayrollConstants.TAX_TYPE_STATE, stateFilingStatus, stateTaxableIncome);

        if (bracketOpt.isEmpty()) {
            return BigDecimal.ZERO; // No warning for state bracket not found (unlike federal)
        }

        TaxRateEntity bracket = bracketOpt.get();

        // Step 5: BR-145 — Calculate annual state tax
        BigDecimal annualStateTax = bracket.getBaseTaxAmount()
                .add(stateTaxableIncome.subtract(bracket.getLowBracketAmount())
                        .multiply(bracket.getTaxRate()))
                .setScale(2, RoundingMode.HALF_UP);

        // Step 6: BR-146 — De-annualize to per-period amount
        return annualStateTax
                .divide(BigDecimal.valueOf(payPeriodsPerYear), 2, RoundingMode.HALF_UP);
    }
}
