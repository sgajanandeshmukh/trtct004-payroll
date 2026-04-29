package com.trtct004.hrpayroll.payrollprocessing.audit.controller;

import com.trtct004.hrpayroll.payrollprocessing.audit.entity.AuditLogEntity;
import com.trtct004.hrpayroll.payrollprocessing.audit.service.PayrollAuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * FR-P02: REST controller for querying the payroll audit trail.
 */
@RestController
@RequestMapping("/api/payroll/audit")
@CrossOrigin(origins = "*")
@Tag(name = "Audit Trail")
public class AuditController {

    private final PayrollAuditService payrollAuditService;

    public AuditController(PayrollAuditService payrollAuditService) {
        this.payrollAuditService = payrollAuditService;
    }

    /**
     * Search audit logs with optional filters.
     * All query parameters are optional; omitting all returns the most recent 50 entries.
     */
    @GetMapping

    @Operation(summary = "Search audit logs", description = "Search audit trail entries with optional filters for entity type, entity ID, and date range.")
    public ResponseEntity<List<AuditLogEntity>> searchAuditLogs(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false) LocalDateTime from,
            @RequestParam(required = false) LocalDateTime to) {
        List<AuditLogEntity> results = payrollAuditService.searchAuditLogs(entityType, entityId, from, to);
        return ResponseEntity.ok(results);
    }

    /**
     * Retrieve the 50 most recent audit log entries.
     */
    @GetMapping("/recent")

    @Operation(summary = "Get recent audit logs", description = "Retrieve the 50 most recent audit trail entries.")
    public ResponseEntity<List<AuditLogEntity>> getRecentAuditLogs() {
        List<AuditLogEntity> results = payrollAuditService.getRecentAuditLogs();
        return ResponseEntity.ok(results);
    }
}
