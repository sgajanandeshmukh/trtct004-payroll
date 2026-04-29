package com.trtct004.hrpayroll.payrollprocessing.taxconfig.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * FR-P03: Tax Configuration Entity — maps to payroll.tax_config.
 * Stores versioned tax configuration values with effective date ranges,
 * enabling automated tax table management without code deployment.
 *
 * Replaces hardcoded PayrollConstants for tax-related values (REG-010 through REG-017).
 * Falls back to PayrollConstants when no active DB configuration is found.
 */
@Entity
@Table(name = "tax_config", schema = "payroll")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaxConfigEntity {

    /** Auto-generated primary key (BIGSERIAL) */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Configuration key (e.g., SS_RATE, SS_WAGE_BASE, MEDICARE_BASE_RATE) */
    @Column(name = "config_key", length = 50, nullable = false)
    private String configKey;

    /** Configuration value as string (parsed to BigDecimal or int by service) */
    @Column(name = "config_value", length = 100, nullable = false)
    private String configValue;

    /** Value type hint: DECIMAL, INTEGER, STRING */
    @Column(name = "value_type", length = 20, nullable = false)
    @Builder.Default
    private String valueType = "DECIMAL";

    /** Effective start date — config is active from this date (inclusive) */
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    /** Effective end date — config is active until this date (inclusive); null = no end date */
    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    /** Human-readable description of this configuration entry */
    @Column(name = "description", length = 200)
    private String description;

    /** Traceability: Hardcoded Value ID from legacy system (e.g., HV-058) */
    @Column(name = "hv_id", length = 10)
    private String hvId;

    /** Audit: user who created this configuration entry */
    @Column(name = "created_by", length = 50, nullable = false)
    private String createdBy;

    /** Audit: timestamp when this configuration entry was created */
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
