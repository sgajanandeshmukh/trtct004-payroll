package com.trtct004.hrpayroll.payrollprocessing.taxconfig.service;

import com.trtct004.hrpayroll.payrollprocessing.taxconfig.entity.TaxConfigEntity;
import com.trtct004.hrpayroll.payrollprocessing.taxconfig.repository.TaxConfigRepository;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * FR-P03: Tax Configuration Service — provides dynamic, effective-date-aware
 * tax configuration lookups with safe fallback to PayrollConstants.
 *
 * Query strategy: DB first, then fallback to hardcoded PayrollConstants.
 * This ensures the system functions correctly even when the tax_config table
 * is empty or has no matching entries for the requested date.
 *
 * SME-REQUIRED: All PayrollConstants fallback values require annual review (REG-010 through REG-017).
 */
@Service
public class TaxConfigService {

    private static final Logger log = LoggerFactory.getLogger(TaxConfigService.class);

    private final TaxConfigRepository taxConfigRepository;

    public TaxConfigService(TaxConfigRepository taxConfigRepository) {
        this.taxConfigRepository = taxConfigRepository;
    }

    /**
     * Retrieve a decimal configuration value for the given key and effective date.
     * Queries the database first; falls back to PayrollConstants if no active entry is found.
     *
     * @param key      configuration key (e.g., "SS_RATE", "SS_WAGE_BASE")
     * @param asOfDate the effective date for the lookup
     * @return the configuration value as BigDecimal
     * @throws IllegalArgumentException if key is not recognized in fallback
     */
    public BigDecimal getDecimalConfig(String key, LocalDate asOfDate) {
        List<TaxConfigEntity> results = taxConfigRepository.findActiveByKeyAndDate(key, asOfDate);

        if (!results.isEmpty()) {
            String value = results.get(0).getConfigValue();
            log.debug("Tax config '{}' resolved from DB: {} (effective as of {})", key, value, asOfDate);
            return new BigDecimal(value);
        }

        // Fallback to PayrollConstants
        log.debug("Tax config '{}' not found in DB for date {}; using PayrollConstants fallback", key, asOfDate);
        return switch (key) {
            case "SS_RATE" -> PayrollConstants.SS_RATE;
            case "SS_WAGE_BASE" -> PayrollConstants.SS_WAGE_BASE;
            case "MEDICARE_BASE_RATE" -> PayrollConstants.MEDICARE_BASE_RATE;
            case "MEDICARE_SURCHARGE_RATE" -> PayrollConstants.MEDICARE_SURCHARGE_RATE;
            case "MEDICARE_SURCHARGE_THRESHOLD" -> PayrollConstants.MEDICARE_SURCHARGE_THRESHOLD;
            case "EXEMPTION_ALLOWANCE_PER_CLAIM" -> PayrollConstants.EXEMPTION_ALLOWANCE_PER_CLAIM;
            default -> throw new IllegalArgumentException(
                    "Unknown decimal tax config key: " + key + " — no DB entry and no PayrollConstants fallback");
        };
    }

    /**
     * Retrieve an integer configuration value for the given key and effective date.
     * Queries the database first; falls back to PayrollConstants if no active entry is found.
     *
     * @param key      configuration key (e.g., "PAY_PERIODS_WEEKLY", "PAY_PERIODS_BIWEEKLY")
     * @param asOfDate the effective date for the lookup
     * @return the configuration value as int
     * @throws IllegalArgumentException if key is not recognized in fallback
     */
    public int getIntegerConfig(String key, LocalDate asOfDate) {
        List<TaxConfigEntity> results = taxConfigRepository.findActiveByKeyAndDate(key, asOfDate);

        if (!results.isEmpty()) {
            String value = results.get(0).getConfigValue();
            log.debug("Tax config '{}' resolved from DB: {} (effective as of {})", key, value, asOfDate);
            return Integer.parseInt(value);
        }

        // Fallback to PayrollConstants
        log.debug("Tax config '{}' not found in DB for date {}; using PayrollConstants fallback", key, asOfDate);
        return switch (key) {
            case "PAY_PERIODS_WEEKLY" -> PayrollConstants.PAY_PERIODS_WEEKLY;
            case "PAY_PERIODS_BIWEEKLY" -> PayrollConstants.PAY_PERIODS_BIWEEKLY;
            default -> throw new IllegalArgumentException(
                    "Unknown integer tax config key: " + key + " — no DB entry and no PayrollConstants fallback");
        };
    }

    /**
     * Retrieve all active tax configuration entries as of the given date.
     *
     * @param asOfDate the effective date for the lookup
     * @return list of all active TaxConfigEntity entries
     */
    public List<TaxConfigEntity> getAllActiveConfigs(LocalDate asOfDate) {
        return taxConfigRepository.findAllActiveAsOf(asOfDate);
    }

    /**
     * Retrieve the full version history for a configuration key.
     *
     * @param key the configuration key
     * @return all TaxConfigEntity entries for that key, ordered by effectiveFrom descending
     */
    public List<TaxConfigEntity> getConfigHistory(String key) {
        return taxConfigRepository.findByConfigKeyOrderByEffectiveFromDesc(key);
    }

    /**
     * Create a new tax configuration entry.
     *
     * @param entity the TaxConfigEntity to persist
     * @return the saved entity with generated ID
     */
    public TaxConfigEntity createConfig(TaxConfigEntity entity) {
        log.info("Creating tax config: key='{}', value='{}', effectiveFrom={}",
                entity.getConfigKey(), entity.getConfigValue(), entity.getEffectiveFrom());
        return taxConfigRepository.save(entity);
    }

    /**
     * Update an existing tax configuration entry.
     *
     * @param id      the ID of the entity to update
     * @param updates the entity containing updated field values
     * @return the updated entity
     * @throws IllegalArgumentException if no entity with the given ID exists
     */
    public TaxConfigEntity updateConfig(Long id, TaxConfigEntity updates) {
        TaxConfigEntity existing = taxConfigRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Tax config entry not found with id: " + id));

        existing.setConfigKey(updates.getConfigKey());
        existing.setConfigValue(updates.getConfigValue());
        existing.setValueType(updates.getValueType());
        existing.setEffectiveFrom(updates.getEffectiveFrom());
        existing.setEffectiveTo(updates.getEffectiveTo());
        existing.setDescription(updates.getDescription());
        existing.setHvId(updates.getHvId());

        log.info("Updating tax config id={}: key='{}', value='{}', effectiveFrom={}",
                id, existing.getConfigKey(), existing.getConfigValue(), existing.getEffectiveFrom());
        return taxConfigRepository.save(existing);
    }
}
