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
 * TRC-072, TRC-075: Timecard Entity — maps to DB-007 (TMCARD / TMREC).
 * Employee hours submitted per pay period; primary key is composite (employeeId + payPeriodEndDate).
 *
 * State machine (STM-002):
 *   T-004: RECEIVED → VALIDATED  (BR-101, HV-037)
 *   T-005: RECEIVED → INVALID    (BR-099, HV-036)
 *   T-006: VALIDATED → CALCULATED (PAYCALC gross pay computed)
 *   T-007: CALCULATED → POSTED   (PAYRPT YTD update)
 *
 * PII: No PII fields directly on this entity (employee ID is a non-personal identifier in this context).
 */
@Entity
@Table(name = "tmcard", schema = "payroll")
@IdClass(TimecardId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimecardEntity {

    /** FLD-DB007-001: Employee ID — composite PK part 1; FK → DB-006.EPEMID */
    @Id
    @Column(name = "tmemid", length = 6, nullable = false)
    private String employeeId;

    /** FLD-DB007-002: Pay Period End Date — composite PK part 2 */
    @Id
    @Column(name = "tmperd", nullable = false)
    private LocalDate payPeriodEndDate;

    /** FLD-DB007-003: Regular Hours — validated 0–80 (BR-092, REG-001, HV-032) */
    @Column(name = "tmregh", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal regularHours = BigDecimal.ZERO;

    /** FLD-DB007-004: Overtime Hours — validated 0–40; zero for contractors (BR-093, REG-002, HV-033) */
    @Column(name = "tmovth", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    /** FLD-DB007-005: Holiday Hours — non-negative (BR-095) */
    @Column(name = "tmhol", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal holidayHours = BigDecimal.ZERO;

    /** FLD-DB007-006: Sick Hours — non-negative (BR-095) */
    @Column(name = "tmsick", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal sickHours = BigDecimal.ZERO;

    /** FLD-DB007-007: Vacation Hours — non-negative (BR-095) */
    @Column(name = "tmvac", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal vacationHours = BigDecimal.ZERO;

    /**
     * FLD-DB007-008: Validation Status (STM-002).
     * Default = RECEIVED (HV-035 'N').
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "tmstat", length = 1, nullable = false)
    @Builder.Default
    private TimecardStatus status = TimecardStatus.RECEIVED;

    /** FLD-DB007-009: Approved By — supervisor employee ID; mandatory (BR-096) */
    @Column(name = "tmaprv", length = 6, nullable = false)
    private String approvedBy;

    // ─────────────────────────────────────────────────────────────────────────
    // STM-002: State machine transition methods
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * T-004: Transition RECEIVED → VALIDATED (BR-101, HV-037).
     */
    public void markValidated() {
        if (this.status != TimecardStatus.RECEIVED) {
            throw new TimecardStateTransitionException("T-004", this.status, TimecardStatus.VALIDATED, employeeId, payPeriodEndDate);
        }
        this.status = TimecardStatus.VALIDATED;
    }

    /**
     * T-005: Transition RECEIVED → INVALID (BR-099, HV-036).
     */
    public void markInvalid() {
        if (this.status != TimecardStatus.RECEIVED) {
            throw new TimecardStateTransitionException("T-005", this.status, TimecardStatus.INVALID, employeeId, payPeriodEndDate);
        }
        this.status = TimecardStatus.INVALID;
    }

    /**
     * T-006: Transition VALIDATED → CALCULATED (PAYCALC, HV-056).
     */
    public void markCalculated() {
        if (this.status != TimecardStatus.VALIDATED) {
            throw new TimecardStateTransitionException("T-006", this.status, TimecardStatus.CALCULATED, employeeId, payPeriodEndDate);
        }
        this.status = TimecardStatus.CALCULATED;
    }

    /**
     * T-007: Transition CALCULATED → POSTED (PAYRPT, HV-072).
     */
    public void markPosted() {
        if (this.status != TimecardStatus.CALCULATED) {
            throw new TimecardStateTransitionException("T-007", this.status, TimecardStatus.POSTED, employeeId, payPeriodEndDate);
        }
        this.status = TimecardStatus.POSTED;
    }

    /**
     * Convenience: total hours across all categories.
     * BR-094: total must not exceed 120 (HV-034, REG-003).
     */
    public BigDecimal totalHours() {
        return regularHours.add(overtimeHours).add(holidayHours).add(sickHours).add(vacationHours);
    }
}
