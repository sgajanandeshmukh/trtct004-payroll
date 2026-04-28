package com.trtct004.hrpayroll.payrollprocessing.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.math.BigDecimal;

/**
 * Deduction Entity — maps to DB-009 (DEDMST / DDREC).
 * Employee voluntary deduction elections with annual cap tracking.
 * Primary key: composite (employeeId + deductionCode) — INFERRED.
 *
 * Update pattern: DDYTD incremented by PAYRPT at each payroll posting (ALG-015).
 * REG-020: Deduction YTD reset schedule may differ from payroll tax YTD reset.
 */
@Entity
@Table(name = "dedmst", schema = "payroll")
@IdClass(DeductionId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeductionEntity {

    /** FLD-DB009-001: Employee ID — composite PK part 1; FK → DB-006.EPEMID */
    @Id
    @Column(name = "ddemid", length = 6, nullable = false)
    private String employeeId;

    /** FLD-DB009-002: Deduction Code — composite PK part 2 */
    @Id
    @Column(name = "ddcode", length = 4, nullable = false)
    private String deductionCode;

    /** FLD-DB009-003: Deduction Description */
    @Column(name = "dddesc", length = 20)
    private String deductionDescription;

    /** FLD-DB009-004: Deduction Type — F=Flat, P=Percentage (HV-053, HV-054) */
    @Column(name = "ddtype", length = 1, nullable = false)
    private String deductionType;

    /** FLD-DB009-005: Deduction Amount or Percent — FINANCIAL */
    @Column(name = "ddamt", precision = 9, scale = 2, nullable = false)
    private BigDecimal deductionAmountOrPercent;

    /** FLD-DB009-006: Annual Maximum — FINANCIAL; null = no cap */
    @Column(name = "ddmaxyr", precision = 11, scale = 2)
    private BigDecimal annualMaximum;

    /** FLD-DB009-007: YTD Deducted — FINANCIAL; updated by PAYRPT (ALG-015) */
    @Column(name = "ddytd", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal ytdDeducted = BigDecimal.ZERO;

    /** FLD-DB009-008: Active Indicator — Y=Active, N=Inactive */
    @Column(name = "ddactv", length = 1, nullable = false)
    @Builder.Default
    private String activeIndicator = "Y";

    public boolean isActive() {
        return "Y".equals(activeIndicator);
    }

    public boolean hasAnnualCap() {
        return annualMaximum != null && annualMaximum.compareTo(BigDecimal.ZERO) > 0;
    }

}
