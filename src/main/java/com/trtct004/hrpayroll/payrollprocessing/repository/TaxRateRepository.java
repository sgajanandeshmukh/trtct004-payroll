package com.trtct004.hrpayroll.payrollprocessing.repository;

import com.trtct004.hrpayroll.payrollprocessing.entity.TaxRateEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.TaxRateId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * TRC-111: Repository for TaxRateEntity (DB-008 TAXMST).
 * DT-022: Tax bracket lookup by tax type and filing status.
 */
@Repository
public interface TaxRateRepository extends JpaRepository<TaxRateEntity, TaxRateId> {

    /**
     * BR-138 / BR-144: Find tax bracket for given type, filing status, and taxable income.
     * Bracket low <= taxable income < bracket high (high may be null for highest bracket).
     */
    @Query("SELECT t FROM TaxRateEntity t " +
           "WHERE t.taxType = :taxType " +
           "AND t.filingStatus = :filingStatus " +
           "AND t.lowBracketAmount <= :taxableIncome " +
           "AND (t.highBracketAmount IS NULL OR t.highBracketAmount > :taxableIncome) " +
           "ORDER BY t.lowBracketAmount DESC")
    Optional<TaxRateEntity> findBracket(
            @Param("taxType") String taxType,
            @Param("filingStatus") String filingStatus,
            @Param("taxableIncome") BigDecimal taxableIncome);
}
