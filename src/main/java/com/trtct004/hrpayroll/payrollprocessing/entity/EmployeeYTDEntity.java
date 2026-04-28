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
 * TRC-044, TRC-109: Employee YTD Entity — maps to DB-006 (EMPMST / EMPREC).
 * Employee profile and year-to-date pay accumulators.
 *
 * PII fields: employeeName (NAME, HIGH), hireDate (IDENTIFIER, MEDIUM).
 * Financial fields: hourlyRate, ytdGrossPay, ytdFederalTax, ytdStateTax, ytdFica, ytdNetPay, ytdDeductions.
 *
 * Update pattern (REG-018, ALG-016):
 *   YTD fields updated by PAYRPT at each payroll posting cycle (BR-170–176).
 *   All other fields are read-only within payroll processing scope.
 *
 * REG-018: YTD accumulators are the source of record for W-2 preparation and statutory tax reporting.
 * REG-019: YTD reset must occur before first payroll posting of new calendar year.
 */
@Entity
@Table(name = "empmst", schema = "payroll")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeYTDEntity {

    /** FLD-DB006-001: Employee ID — primary key */
    @Id
    @Column(name = "epemid", length = 6, nullable = false)
    private String employeeId;

    /** FLD-DB006-002: Employee Name — PII: NAME, HIGH */
    @Column(name = "epname", length = 30, nullable = false)
    private String employeeName;

    /** FLD-DB006-003: Department Code — used for shift differential (BR-115/116, ALG-007) */
    @Column(name = "epdept", length = 4)
    private String departmentCode;

    /** FLD-DB006-004: Employment Type — F=Full-Time, P=Part-Time, C=Contractor */
    @Convert(converter = EmployeeTypeConverter.class)
    @Column(name = "eptype", length = 1, nullable = false)
    private EmployeeType employmentType;

    /** FLD-DB006-005: Employment Status — A=Active, T=Terminated */
    @Column(name = "epstat", length = 1, nullable = false)
    @Builder.Default
    private String employmentStatus = "A";

    /** FLD-DB006-006: Hire Date — PII: IDENTIFIER, MEDIUM */
    @Column(name = "ephdat", nullable = false)
    private LocalDate hireDate;

    /** FLD-DB006-007: Hourly Rate — FINANCIAL; base compensation rate */
    @Column(name = "eprate", precision = 9, scale = 2, nullable = false)
    private BigDecimal hourlyRate;

    /** FLD-DB006-008: Pay Frequency — W=Weekly, B=Bi-Weekly */
    @Column(name = "eppayf", length = 1, nullable = false)
    private String payFrequency;

    /** FLD-DB006-009: Federal Filing Status — S=Single, M=Married, H=Head of Household */
    @Column(name = "epfedx", length = 1, nullable = false)
    private String federalFilingStatus;

    /** FLD-DB006-010: Federal Exemptions — number of federal exemption allowances claimed */
    @Column(name = "epfexm")
    @Builder.Default
    private Integer federalExemptions = 0;

    /** FLD-DB006-011: State Filing Status */
    @Column(name = "epstex", length = 1, nullable = false)
    private String stateFilingStatus;

    /** FLD-DB006-012: State Exemptions */
    @Column(name = "epsexm")
    @Builder.Default
    private Integer stateExemptions = 0;

    /** FLD-DB006-013: YTD Gross Pay — FINANCIAL; W-2 source (REG-018, BR-170) */
    @Column(name = "epytdg", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal ytdGrossPay = BigDecimal.ZERO;

    /** FLD-DB006-014: YTD Federal Tax — FINANCIAL; W-2 source (REG-018, BR-171) */
    @Column(name = "epytdf", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal ytdFederalTax = BigDecimal.ZERO;

    /** FLD-DB006-015: YTD State Tax — FINANCIAL (REG-018, BR-172) */
    @Column(name = "epytds", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal ytdStateTax = BigDecimal.ZERO;

    /** FLD-DB006-016: YTD FICA — FINANCIAL; SS+Medicare; W-2 source (REG-018, BR-173) */
    @Column(name = "epytdi", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal ytdFica = BigDecimal.ZERO;

    /** FLD-DB006-017: YTD Net Pay — FINANCIAL (REG-018, BR-174) */
    @Column(name = "epytdn", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal ytdNetPay = BigDecimal.ZERO;

    /** FLD-DB006-018: YTD Deductions — FINANCIAL (REG-018, BR-175) */
    @Column(name = "epytdd", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal ytdDeductions = BigDecimal.ZERO;

    /** FLD-DB006-019: Last Pay Date — updated by PAYRPT each cycle (BR-176, ALG-016) */
    @Column(name = "eplpdt")
    private LocalDate lastPayDate;

    /**
     * Returns true if this employee is active.
     * BR-091: employee status must = 'A' (Active) for timecard validation to pass.
     */
    public boolean isActive() {
        return "A".equals(employmentStatus);
    }

}
