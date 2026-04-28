package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * TRC-066: Tax Configuration Service
 * REG-010 to REG-017: Validates and loads tax rate configuration.
 *
 * SME-REQUIRED: All values must be reviewed by Payroll Tax SME, Legal, and Finance
 * teams before the first payroll run of each new tax year.
 */
@Service
public class TaxConfigurationService {

    /**
     * REG-010 to REG-017: Validate that all tax rate constants are within expected ranges.
     * Throws IllegalStateException if any value is out of range (defensive validation at startup).
     */
    public void validateTaxRates() {
        // REG-010: SS rate 6.20%
        assertPositive("SS_RATE", PayrollConstants.SS_RATE);
        // REG-011: SS wage base must be positive
        assertPositive("SS_WAGE_BASE", PayrollConstants.SS_WAGE_BASE);
        // REG-012: Medicare base rate 1.45%
        assertPositive("MEDICARE_BASE_RATE", PayrollConstants.MEDICARE_BASE_RATE);
        // REG-013: Medicare surcharge rate 0.90%
        assertPositive("MEDICARE_SURCHARGE_RATE", PayrollConstants.MEDICARE_SURCHARGE_RATE);
        // REG-014: Medicare surcharge threshold must be positive
        assertPositive("MEDICARE_SURCHARGE_THRESHOLD", PayrollConstants.MEDICARE_SURCHARGE_THRESHOLD);
        // REG-015: Exemption allowance must be positive
        assertPositive("EXEMPTION_ALLOWANCE_PER_CLAIM", PayrollConstants.EXEMPTION_ALLOWANCE_PER_CLAIM);
        // REG-016: Weekly periods per year must be 52
        if (PayrollConstants.PAY_PERIODS_WEEKLY != 52) {
            throw new IllegalStateException("REG-016: PAY_PERIODS_WEEKLY must be 52; found " + PayrollConstants.PAY_PERIODS_WEEKLY);
        }
        // REG-017: Bi-weekly periods per year must be 26
        if (PayrollConstants.PAY_PERIODS_BIWEEKLY != 26) {
            throw new IllegalStateException("REG-017: PAY_PERIODS_BIWEEKLY must be 26; found " + PayrollConstants.PAY_PERIODS_BIWEEKLY);
        }
    }

    /**
     * Load and return current tax configuration as a map.
     * Useful for reporting and audit trail purposes.
     */
    public Map<String, Object> loadTaxConfiguration() {
        Map<String, Object> config = new HashMap<>();
        config.put("SS_RATE", PayrollConstants.SS_RATE);
        config.put("SS_WAGE_BASE", PayrollConstants.SS_WAGE_BASE);
        config.put("MEDICARE_BASE_RATE", PayrollConstants.MEDICARE_BASE_RATE);
        config.put("MEDICARE_SURCHARGE_RATE", PayrollConstants.MEDICARE_SURCHARGE_RATE);
        config.put("MEDICARE_SURCHARGE_THRESHOLD", PayrollConstants.MEDICARE_SURCHARGE_THRESHOLD);
        config.put("EXEMPTION_ALLOWANCE_PER_CLAIM", PayrollConstants.EXEMPTION_ALLOWANCE_PER_CLAIM);
        config.put("PAY_PERIODS_WEEKLY", PayrollConstants.PAY_PERIODS_WEEKLY);
        config.put("PAY_PERIODS_BIWEEKLY", PayrollConstants.PAY_PERIODS_BIWEEKLY);
        return config;
    }

    private void assertPositive(String name, BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Tax configuration error: " + name + " must be positive; found " + value);
        }
    }
}
