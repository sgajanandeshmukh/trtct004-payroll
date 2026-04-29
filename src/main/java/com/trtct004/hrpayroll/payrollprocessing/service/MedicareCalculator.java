package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.taxconfig.service.TaxConfigService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * TRC-040, TRC-058: Medicare Calculator
 * ALG-012: Medicare Tax with High-Earner Surcharge
 * DT-020: Medicare Tax with High-Earner Surcharge
 *
 * BR-150: Base Medicare = gross pay x 1.45% (REG-012, HV-060)
 * BR-151: Surcharge = gross pay x 0.90% when YTD > $200,000 (REG-013/014, HV-061/062)
 * BR-152: No surcharge when YTD <= $200,000
 *
 * FR-P03: Now uses TaxConfigService for dynamic rate/threshold lookup with
 * effective-date awareness. Falls back to PayrollConstants when no DB config exists.
 *
 * SME-REQUIRED: All rate and threshold values require annual review (REG-012-014).
 * All financial calculations use BigDecimal with HALF_UP rounding.
 */
@Service
public class MedicareCalculator {

    private final TaxConfigService taxConfigService;

    public MedicareCalculator(TaxConfigService taxConfigService) {
        this.taxConfigService = taxConfigService;
    }

    /**
     * ALG-012: Calculate total Medicare tax for a pay period.
     *
     * Backward-compatible overload — uses today's date as the effective date.
     *
     * @param grossPay  gross pay for the current period
     * @param ytdGross  year-to-date gross before this period
     * @return total Medicare tax amount (base + surcharge if applicable)
     */
    public BigDecimal calculateMedicareTax(BigDecimal grossPay, BigDecimal ytdGross) {
        return calculateMedicareTax(grossPay, ytdGross, LocalDate.now());
    }

    /**
     * ALG-012: Calculate total Medicare tax for a pay period with effective date.
     *
     * @param grossPay  gross pay for the current period
     * @param ytdGross  year-to-date gross before this period
     * @param asOfDate  effective date for tax configuration lookup
     * @return total Medicare tax amount (base + surcharge if applicable)
     */
    public BigDecimal calculateMedicareTax(BigDecimal grossPay, BigDecimal ytdGross, LocalDate asOfDate) {
        // Step 1: BR-150 — Base Medicare tax (always applied, no cap)
        BigDecimal medicareBaseRate = taxConfigService.getDecimalConfig("MEDICARE_BASE_RATE", asOfDate);
        BigDecimal baseMedicare = grossPay
                .multiply(medicareBaseRate)
                .setScale(2, RoundingMode.HALF_UP);

        // Steps 2-4: BR-151/152 — Apply surcharge if applicable
        BigDecimal surcharge = applyMedicareSurcharge(grossPay, ytdGross, asOfDate);

        return baseMedicare.add(surcharge).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * ALG-012 Step 2-3: Evaluate and calculate Additional Medicare Tax surcharge.
     * DT-020: Surcharge applies when YTD gross exceeds $200,000 (REG-014, HV-062).
     *
     * Backward-compatible overload — uses today's date as the effective date.
     *
     * @param grossPay  gross pay for the current period
     * @param ytdGross  year-to-date gross before this period
     * @return surcharge amount (0.00 if threshold not exceeded or not crossed)
     */
    public BigDecimal applyMedicareSurcharge(BigDecimal grossPay, BigDecimal ytdGross) {
        return applyMedicareSurcharge(grossPay, ytdGross, LocalDate.now());
    }

    /**
     * ALG-012 Step 2-3: Evaluate and calculate Additional Medicare Tax surcharge.
     * DT-020: Surcharge applies when YTD gross exceeds threshold (REG-014, HV-062).
     *
     * Three cases (DEF-004 fix — previously missing Case 2 pro-ration):
     *   Case 1 — YTD already above threshold before this period -> full surcharge on entire gross
     *   Case 2 — This period crosses the threshold -> surcharge only on the amount above threshold
     *   Case 3 — No crossing this period -> no surcharge
     *
     * IRS rule: Employer must begin withholding once wages exceed $200,000 in the pay period
     * they cross that threshold (IRS Publication 15, Additional Medicare Tax).
     *
     * @param grossPay  gross pay for the current period
     * @param ytdGross  year-to-date gross before this period
     * @param asOfDate  effective date for tax configuration lookup
     * @return surcharge amount (0.00 if threshold not exceeded or not crossed)
     */
    public BigDecimal applyMedicareSurcharge(BigDecimal grossPay, BigDecimal ytdGross, LocalDate asOfDate) {
        BigDecimal threshold = taxConfigService.getDecimalConfig("MEDICARE_SURCHARGE_THRESHOLD", asOfDate);
        BigDecimal surchargeRate = taxConfigService.getDecimalConfig("MEDICARE_SURCHARGE_RATE", asOfDate);

        // Case 1: BR-151 — YTD already above threshold; full surcharge on entire period gross
        if (ytdGross.compareTo(threshold) > 0) {
            return grossPay
                    .multiply(surchargeRate)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // Case 2: BR-151 partial — this period crosses the threshold; pro-rate surcharge
        BigDecimal projectedYtd = ytdGross.add(grossPay);
        if (projectedYtd.compareTo(threshold) > 0) {
            BigDecimal amountAboveThreshold = projectedYtd.subtract(threshold);
            return amountAboveThreshold
                    .multiply(surchargeRate)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // Case 3: BR-152 — no threshold crossing; no surcharge
        return BigDecimal.ZERO;
    }
}
