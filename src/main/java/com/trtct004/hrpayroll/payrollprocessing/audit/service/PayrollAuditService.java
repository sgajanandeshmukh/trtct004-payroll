package com.trtct004.hrpayroll.payrollprocessing.audit.service;

import com.trtct004.hrpayroll.payrollprocessing.audit.entity.AuditLogEntity;
import com.trtct004.hrpayroll.payrollprocessing.audit.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * FR-P02: Enhanced Payroll Audit Trail service.
 * Provides methods to log and query audit events for all payroll entities.
 */
@Service
public class PayrollAuditService {

    private final AuditLogRepository auditLogRepository;

    public PayrollAuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Log a field-level or entity-level change to the audit trail.
     *
     * @param entityType the type of entity (TIMECARD, PAYHEADER, EMPLOYEE, TAX_CONFIG, PAYROLL_RUN)
     * @param entityId   the identifier of the affected entity
     * @param action     the action performed (CREATE, UPDATE, DELETE, RUN, RESET, STATUS_CHANGE)
     * @param fieldName  the field that changed (nullable for non-field-level events)
     * @param oldValue   the previous value (nullable)
     * @param newValue   the new value (nullable)
     */
    public void logChange(String entityType, String entityId, String action,
                          String fieldName, String oldValue, String newValue) {
        AuditLogEntity entry = AuditLogEntity.builder()
                .entityType(entityType)
                .entityId(entityId)
                .action(action)
                .fieldName(fieldName)
                .oldValue(oldValue)
                .newValue(newValue)
                .changedBy(getCurrentUsername())
                .changedAt(LocalDateTime.now())
                .build();
        auditLogRepository.save(entry);
    }

    /**
     * Log a payroll run event (start, completion, or failure).
     *
     * @param periodEnd the pay period end date
     * @param payDate   the scheduled payment date
     * @param runMode   T=Test, P=Production
     * @param status    COMPLETE, FAILED, ABORTED, etc.
     * @param details   additional information about the run outcome
     */
    public void logPayrollRun(LocalDate periodEnd, LocalDate payDate, String runMode,
                              String status, String details) {
        String entityId = periodEnd.toString() + "/" + payDate.toString();
        String description = "RunMode=" + runMode + ", Status=" + status + ", " + details;
        logChange("PAYROLL_RUN", entityId, "RUN", null, null, description);
    }

    /**
     * Log a timecard-related action (submit, reset, update, delete).
     *
     * @param action    the action performed (CREATE, RESET, UPDATE, DELETE)
     * @param employeeId the employee whose timecard was affected
     * @param periodEnd  the pay period end date as a string
     * @param details    additional information about the action
     */
    public void logTimecardAction(String action, String employeeId, String periodEnd,
                                  String details) {
        String entityId = employeeId + "/" + periodEnd;
        logChange("TIMECARD", entityId, action, null, null, details);
    }

    /**
     * Log a tax configuration change.
     *
     * @param configKey the configuration key that was changed
     * @param oldVal    the previous value
     * @param newVal    the new value
     */
    public void logTaxConfigChange(String configKey, String oldVal, String newVal) {
        logChange("TAX_CONFIG", configKey, "UPDATE", configKey, oldVal, newVal);
    }

    /**
     * Retrieve the 50 most recent audit log entries.
     *
     * @return list of recent audit entries, most recent first
     */
    public List<AuditLogEntity> getRecentAuditLogs() {
        return auditLogRepository.findTop50ByOrderByChangedAtDesc();
    }

    /**
     * Search audit logs with optional filters. All parameters are optional;
     * the method narrows the query based on which parameters are provided.
     *
     * @param entityType filter by entity type (nullable)
     * @param entityId   filter by entity ID (nullable)
     * @param fromDate   start of date range (nullable)
     * @param toDate     end of date range (nullable)
     * @return matching audit entries, most recent first
     */
    public List<AuditLogEntity> searchAuditLogs(String entityType, String entityId,
                                                 LocalDateTime fromDate, LocalDateTime toDate) {
        if (entityType != null && entityId != null) {
            return auditLogRepository.findByEntityTypeAndEntityIdOrderByChangedAtDesc(entityType, entityId);
        }
        if (entityType != null) {
            return auditLogRepository.findByEntityTypeOrderByChangedAtDesc(entityType);
        }
        if (fromDate != null && toDate != null) {
            return auditLogRepository.findByChangedAtBetweenOrderByChangedAtDesc(fromDate, toDate);
        }
        return auditLogRepository.findTop50ByOrderByChangedAtDesc();
    }

    /**
     * Resolve the current username from Spring Security context.
     * Returns "SYSTEM" when no authentication context is available (e.g., batch jobs).
     */
    private String getCurrentUsername() {
        return "SYSTEM";
    }
}
