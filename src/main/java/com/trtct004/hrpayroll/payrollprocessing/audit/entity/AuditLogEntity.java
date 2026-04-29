package com.trtct004.hrpayroll.payrollprocessing.audit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * FR-P02: Enhanced Payroll Audit Trail.
 * JPA entity mapped to payroll.audit_log for tracking all payroll-related changes.
 */
@Entity
@Table(name = "audit_log", schema = "payroll")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /** Entity type: TIMECARD, PAYHEADER, EMPLOYEE, TAX_CONFIG, PAYROLL_RUN */
    @Column(name = "entity_type", length = 50, nullable = false)
    private String entityType;

    /** Identifier of the affected entity */
    @Column(name = "entity_id", length = 100, nullable = false)
    private String entityId;

    /** Action performed: CREATE, UPDATE, DELETE, RUN, RESET, STATUS_CHANGE */
    @Column(name = "action", length = 20, nullable = false)
    private String action;

    /** Name of the field that changed (nullable for non-field-level events) */
    @Column(name = "field_name", length = 50)
    private String fieldName;

    /** Previous value before the change */
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    /** New value after the change */
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    /** Username of the person or system that made the change */
    @Column(name = "changed_by", length = 50, nullable = false)
    private String changedBy;

    /** Timestamp of the change, defaults to current time */
    @Builder.Default
    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt = LocalDateTime.now();
}
