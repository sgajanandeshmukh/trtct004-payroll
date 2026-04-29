package com.trtct004.hrpayroll.payrollprocessing.scheduling.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * FR-P04: Payroll Calendar Entity.
 * Tracks scheduled, executed, and cancelled payroll runs.
 */
@Entity
@Table(name = "payroll_calendar", schema = "payroll")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollCalendarEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pay_period_end", nullable = false)
    private LocalDate payPeriodEnd;

    @Column(name = "pay_date", nullable = false)
    private LocalDate payDate;

    @Column(name = "run_mode", length = 1, nullable = false)
    @Builder.Default
    private String runMode = "P";

    @Column(name = "status", length = 20, nullable = false)
    @Builder.Default
    private String status = "SCHEDULED";

    @Column(name = "scheduled_by", length = 50)
    private String scheduledBy;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Column(name = "executed_at")
    private LocalDateTime executedAt;

    @Column(name = "result_status", length = 20)
    private String resultStatus;

    @Column(name = "processed_count")
    private Integer processedCount;

    @Column(name = "error_count")
    private Integer errorCount;

    @Column(name = "notes", length = 500)
    private String notes;
}
