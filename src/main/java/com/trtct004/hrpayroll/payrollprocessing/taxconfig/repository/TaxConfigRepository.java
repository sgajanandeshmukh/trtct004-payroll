package com.trtct004.hrpayroll.payrollprocessing.taxconfig.repository;

import com.trtct004.hrpayroll.payrollprocessing.taxconfig.entity.TaxConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * FR-P03: Repository for tax configuration lookups.
 * Supports effective-date-aware queries for dynamic tax table management.
 */
@Repository
public interface TaxConfigRepository extends JpaRepository<TaxConfigEntity, Long> {

    /**
     * Find active configuration entries for a given key as of a specific date.
     * Returns entries where effectiveFrom <= asOfDate and (effectiveTo is null or effectiveTo >= asOfDate).
     * Ordered by effectiveFrom descending so the most recent matching entry is first.
     *
     * @param key      the configuration key (e.g., "SS_RATE")
     * @param asOfDate the date to evaluate against
     * @return list of matching active configurations, most recent first
     */
    @Query("SELECT t FROM TaxConfigEntity t WHERE t.configKey = :key " +
           "AND t.effectiveFrom <= :asOfDate " +
           "AND (t.effectiveTo IS NULL OR t.effectiveTo >= :asOfDate) " +
           "ORDER BY t.effectiveFrom DESC")
    List<TaxConfigEntity> findActiveByKeyAndDate(
            @Param("key") String key,
            @Param("asOfDate") LocalDate asOfDate);

    /**
     * Find all versions of a configuration key, ordered by effectiveFrom descending.
     * Used for viewing configuration history.
     *
     * @param configKey the configuration key
     * @return all configuration entries for that key
     */
    List<TaxConfigEntity> findByConfigKeyOrderByEffectiveFromDesc(String configKey);

    /**
     * Find all active configuration entries as of a given date.
     * Used for listing the full active tax configuration table.
     *
     * @param asOfDate the date to evaluate against
     * @return all active configuration entries, ordered by configKey
     */
    @Query("SELECT t FROM TaxConfigEntity t WHERE t.effectiveFrom <= :asOfDate " +
           "AND (t.effectiveTo IS NULL OR t.effectiveTo >= :asOfDate) " +
           "ORDER BY t.configKey")
    List<TaxConfigEntity> findAllActiveAsOf(@Param("asOfDate") LocalDate asOfDate);
}
