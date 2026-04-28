package com.trtct004.hrpayroll.payrollprocessing.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Payroll Error Entity — maps to DB-011 (PAYERR / ERREC).
 * Write-only error sink capturing validation and processing errors from all payroll programs.
 *
 * Note: DB-011 composite key (employeeId + errorDate) is non-unique in practice.
 * A surrogate auto-increment ID is used as the true primary key (SME-010).
 * Writers: PAYVAL (E-codes), PAYCALC (C001), PAYTAX (T001), PAYRPT (P001).
 */
@Entity
@Table(name = "payerr", schema = "payroll")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollErrorEntity {

    /** Surrogate primary key — auto-increment (resolves SME-010 non-unique legacy key) */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "erseq")
    private Long id;

    /** FLD-DB011-001: Employee ID — FK → DB-006.EPEMID */
    @Column(name = "eremid", length = 6, nullable = false)
    private String employeeId;

    /** FLD-DB011-002: Program Name — identifies source payroll program */
    @Column(name = "erpgm", length = 10, nullable = false)
    private String programName;

    /** FLD-DB011-003: Error Code — E001–E009 (PAYVAL), C001 (PAYCALC), T001 (PAYTAX), P001 (PAYRPT) */
    @Column(name = "ercode", length = 4, nullable = false)
    private String errorCode;

    /** FLD-DB011-004: Error Description */
    @Column(name = "erdesc", length = 50)
    private String errorDescription;

    /** FLD-DB011-005: Error Date */
    @Column(name = "erdate", nullable = false)
    private LocalDate errorDate;

    /** FLD-DB011-006: Error Time */
    @Column(name = "ertime")
    private LocalTime errorTime;

    // Explicit getters generated manually (Lombok @Getter not processing on Java 25)
    public Long getId() {
        return id;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getProgramName() {
        return programName;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorDescription() {
        return errorDescription;
    }

    public LocalDate getErrorDate() {
        return errorDate;
    }

    public LocalTime getErrorTime() {
        return errorTime;
    }

    // Explicit setters generated manually (Lombok @Setter not processing on Java 25)
    public void setId(Long id) {
        this.id = id;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public void setErrorDescription(String errorDescription) {
        this.errorDescription = errorDescription;
    }

    public void setErrorDate(LocalDate errorDate) {
        this.errorDate = errorDate;
    }

    public void setErrorTime(LocalTime errorTime) {
        this.errorTime = errorTime;
    }

    // Builder method generated manually (Lombok @Builder not processing on Java 25)
    public static PayrollErrorEntityBuilder builder() {
        return new PayrollErrorEntityBuilder();
    }

    public static class PayrollErrorEntityBuilder {
        private Long id;
        private String employeeId;
        private String programName;
        private String errorCode;
        private String errorDescription;
        private LocalDate errorDate;
        private LocalTime errorTime;

        public PayrollErrorEntityBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public PayrollErrorEntityBuilder employeeId(String employeeId) {
            this.employeeId = employeeId;
            return this;
        }

        public PayrollErrorEntityBuilder programName(String programName) {
            this.programName = programName;
            return this;
        }

        public PayrollErrorEntityBuilder errorCode(String errorCode) {
            this.errorCode = errorCode;
            return this;
        }

        public PayrollErrorEntityBuilder errorDescription(String errorDescription) {
            this.errorDescription = errorDescription;
            return this;
        }

        public PayrollErrorEntityBuilder errorDate(LocalDate errorDate) {
            this.errorDate = errorDate;
            return this;
        }

        public PayrollErrorEntityBuilder errorTime(LocalTime errorTime) {
            this.errorTime = errorTime;
            return this;
        }

        public PayrollErrorEntity build() {
            PayrollErrorEntity entity = new PayrollErrorEntity();
            entity.id = this.id;
            entity.employeeId = this.employeeId;
            entity.programName = this.programName;
            entity.errorCode = this.errorCode;
            entity.errorDescription = this.errorDescription;
            entity.errorDate = this.errorDate;
            entity.errorTime = this.errorTime;
            return entity;
        }
    }
}
