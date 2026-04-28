package com.trtct004.hrpayroll.payrollprocessing.adapter;

import com.trtct004.hrpayroll.payrollprocessing.entity.TaxRateEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.TaxRateRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * TRC-084: Tax Rate Adapter — EXT-004
 * Loads tax rate tables from DB-008 (TAXMST).
 * BR-138/144: Federal and state bracket lookup.
 * REG-010 to REG-017: All rates require annual SME review.
 */
@Component
public class TaxRateAdapter {

    private final TaxRateRepository taxRateRepository;

    public TaxRateAdapter(TaxRateRepository taxRateRepository) {
        this.taxRateRepository = taxRateRepository;
    }

    /**
     * EXT-004: Load all tax rate table entries.
     * Used at startup to validate tax rate data completeness.
     */
    public List<TaxRateEntity> loadTaxRateTables() {
        return taxRateRepository.findAll();
    }
}
