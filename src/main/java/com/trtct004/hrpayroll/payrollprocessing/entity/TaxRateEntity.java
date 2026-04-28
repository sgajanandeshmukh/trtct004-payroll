package com.trtct004.hrpayroll.payrollprocessing.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Tax Rate Entity — maps to DB-008 (TAXMST / TXREC).
 * Progressive federal and state income tax brackets.
 * Read-only within payroll processing scope.
 * Primary key: composite (taxType + filingStatus + lowBracketAmount) — INFERRED.
 *
 * DT-022: Tax bracket lookup by tax type and filing status.
 * REG-010 through REG-017: All rate values require annual SME review.
 */
@Entity
@Table(name = "taxmst", schema = "payroll")
@IdClass(TaxRateId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxRateEntity {

    /** FLD-DB008-001: Tax Type — F=Federal, S=State */
    @Id
    @Column(name = "txtype", length = 1, nullable = false)
    private String taxType;

    /** FLD-DB008-002: Filing Status — S=Single, M=Married, H=Head of Household */
    @Id
    @Column(name = "txstat", length = 1, nullable = false)
    private String filingStatus;

    /** FLD-DB008-003: Low Bracket Amount — FINANCIAL; lower bound of taxable income bracket */
    @Id
    @Column(name = "txlobr", precision = 11, scale = 2, nullable = false)
    private BigDecimal lowBracketAmount;

    /** FLD-DB008-004: High Bracket Amount — FINANCIAL; null for highest bracket */
    @Column(name = "txhibr", precision = 11, scale = 2)
    private BigDecimal highBracketAmount;

    /** FLD-DB008-005: Tax Rate — marginal rate for income within this bracket (e.g., 0.2200 = 22%) */
    @Column(name = "txrate", precision = 5, scale = 4, nullable = false)
    private BigDecimal taxRate;

    /** FLD-DB008-006: Base Tax Amount — FINANCIAL; pre-calculated cumulative tax up to low bracket */
    @Column(name = "txbase", precision = 9, scale = 2)
    @Builder.Default
    private BigDecimal baseTaxAmount = BigDecimal.ZERO;

    /** FLD-DB008-007: Effective Date — date this bracket rate became effective */
    @Column(name = "txefdt")
    private LocalDate effectiveDate;

}
