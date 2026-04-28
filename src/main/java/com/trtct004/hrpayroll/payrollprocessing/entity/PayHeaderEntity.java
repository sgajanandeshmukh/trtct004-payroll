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
 * TRC-073, TRC-076: Pay Header Entity — maps to DB-010 (PAYHDR / PHREC).
 * Computed pay record per employee per pay period.
 *
 * State machine (STM-003):
 *   T-007: OPEN → CALCULATING
 *   T-008: CALCULATING → CALCULATED  (PAYCALC writes record — BR-127/128, HV-056 'C')
 *   T-009: CALCULATED → POSTING
 *   T-010: POSTING → POSTED          (PAYRPT stamps record — BR-183, HV-072 'P')
 *   T-011: POSTED → CLOSED
 *
 * Record lifecycle:
 *   1. PAYCALC creates/updates with gross pay + deductions; status = CALCULATED; tax fields = 0 (BR-129)
 *   2. PAYTAX updates tax + net pay fields; status remains CALCULATED (BR-156)
 *   3. PAYRPT marks status = POSTED; stamps pay date (BR-183)
 *
 * Financial fields: all monetary amounts use BigDecimal.
 */
@Entity
@Table(name = "payhdr", schema = "payroll")
@IdClass(PayHeaderId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayHeaderEntity {

    /** FLD-DB010-001: Employee ID — composite PK part 1; FK → DB-006.EPEMID */
    @Id
    @Column(name = "phemid", length = 6, nullable = false)
    private String employeeId;

    /** FLD-DB010-002: Pay Period End Date — composite PK part 2 */
    @Id
    @Column(name = "phperd", nullable = false)
    private LocalDate payPeriodEndDate;

    /** FLD-DB010-003: Employee Name — denormalized from EMPMST at time of calculation */
    @Column(name = "phname", length = 30)
    private String employeeName;

    /** FLD-DB010-004: Department — denormalized from EMPMST at time of calculation */
    @Column(name = "phdept", length = 4)
    private String department;

    /** FLD-DB010-005: Regular Hours Paid */
    @Column(name = "phregh", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal regularHoursPaid = BigDecimal.ZERO;

    /** FLD-DB010-006: Overtime Hours Paid */
    @Column(name = "phovth", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal overtimeHoursPaid = BigDecimal.ZERO;

    /** FLD-DB010-007: Other Hours Paid (holiday + sick + vacation) — BR-126 */
    @Column(name = "phothh", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal otherHoursPaid = BigDecimal.ZERO;

    /** FLD-DB010-008: Pay Rate — FINANCIAL; copied from EMPMST at time of calculation */
    @Column(name = "phrate", precision = 9, scale = 2, nullable = false)
    private BigDecimal payRate;

    /** FLD-DB010-009: Gross Pay — FINANCIAL; set by PAYCALC (BR-118, ALG-004) */
    @Column(name = "phgrss", precision = 11, scale = 2, nullable = false)
    @Builder.Default
    private BigDecimal grossPay = BigDecimal.ZERO;

    /** FLD-DB010-010: Federal Tax Withheld — FINANCIAL; set by PAYTAX (ALG-009); initialized to 0 (BR-129) */
    @Column(name = "phfedx", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal federalTaxWithheld = BigDecimal.ZERO;

    /** FLD-DB010-011: State Tax Withheld — FINANCIAL; set by PAYTAX (ALG-010); initialized to 0 (BR-129) */
    @Column(name = "phstax", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal stateTaxWithheld = BigDecimal.ZERO;

    /** FLD-DB010-012: FICA Tax Withheld — FINANCIAL; set by PAYTAX (ALG-013); initialized to 0 (BR-129) */
    @Column(name = "phfica", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal ficaTaxWithheld = BigDecimal.ZERO;

    /** FLD-DB010-013: Total Deductions — FINANCIAL; set by PAYCALC (ALG-008) */
    @Column(name = "phdedt", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal totalDeductions = BigDecimal.ZERO;

    /** FLD-DB010-014: Net Pay — FINANCIAL; set by PAYTAX (ALG-013, BR-154); initialized to 0 (BR-129) */
    @Column(name = "phnetp", precision = 11, scale = 2)
    @Builder.Default
    private BigDecimal netPay = BigDecimal.ZERO;

    /** FLD-DB010-015: Pay Date — scheduled payment date */
    @Column(name = "phpdat", nullable = false)
    private LocalDate payDate;

    /**
     * FLD-DB010-016: Processing Status (STM-003).
     * Default = OPEN.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "phstat", length = 1, nullable = false)
    @Builder.Default
    private PayHeaderStatus status = PayHeaderStatus.OPEN;

    // ─────────────────────────────────────────────────────────────────────────
    // STM-003: State machine transition methods
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * T-008: Transition to CALCULATED after PAYCALC completes (BR-127/128, HV-056).
     */
    public void markCalculated() {
        if (this.status != PayHeaderStatus.OPEN && this.status != PayHeaderStatus.CALCULATING) {
            throw new PayHeaderStateTransitionException("T-008", this.status, PayHeaderStatus.CALCULATED, employeeId, payPeriodEndDate);
        }
        this.status = PayHeaderStatus.CALCULATED;
    }

    /**
     * T-010: Transition to POSTED after PAYRPT completes (BR-183, HV-072).
     */
    public void markPosted(LocalDate actualPayDate) {
        if (this.status != PayHeaderStatus.CALCULATED && this.status != PayHeaderStatus.POSTING) {
            throw new PayHeaderStateTransitionException("T-010", this.status, PayHeaderStatus.POSTED, employeeId, payPeriodEndDate);
        }
        this.payDate = actualPayDate;
        this.status = PayHeaderStatus.POSTED;
    }
}
