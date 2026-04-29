package com.trtct004.hrpayroll.payrollprocessing.scheduling.controller;

import com.trtct004.hrpayroll.payrollprocessing.scheduling.entity.PayrollCalendarEntity;
import com.trtct004.hrpayroll.payrollprocessing.scheduling.service.PayrollSchedulingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * FR-P04: Payroll Scheduling Controller.
 * Manages payroll calendar entries: schedule, cancel, execute, and preview.
 */
@RestController
@RequestMapping("/api/payroll/schedule")
@CrossOrigin(origins = "*")
@Tag(name = "Payroll Scheduling", description = "Schedule, cancel, execute, and preview payroll runs")
public class PayrollSchedulingController {

    private final PayrollSchedulingService schedulingService;

    public PayrollSchedulingController(PayrollSchedulingService schedulingService) {
        this.schedulingService = schedulingService;
    }

    /**
     * List all calendar entries ordered by pay period end date descending.
     */
    @GetMapping

    @Operation(summary = "List all scheduled payroll runs")
    public ResponseEntity<List<PayrollCalendarEntity>> getAllCalendarEntries() {
        List<PayrollCalendarEntity> entries = schedulingService.getAllCalendarEntries();
        return ResponseEntity.ok(entries);
    }

    /**
     * Schedule a new payroll run.
     */
    @PostMapping

    @Operation(summary = "Schedule a new payroll run")
    public ResponseEntity<?> scheduleRun(@RequestBody Map<String, String> request) {
        try {
            LocalDate payPeriodEnd = LocalDate.parse(request.get("payPeriodEnd"));
            LocalDate payDate = LocalDate.parse(request.get("payDate"));
            String runMode = request.getOrDefault("runMode", "P");
            String notes = request.get("notes");
            String scheduledBy = request.getOrDefault("scheduledBy", "SYSTEM");

            PayrollCalendarEntity entry = schedulingService.scheduleRun(
                    payPeriodEnd, payDate, runMode, notes, scheduledBy);
            return ResponseEntity.status(HttpStatus.CREATED).body(entry);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Cancel a scheduled payroll run.
     */
    @DeleteMapping("/{id}")

    @Operation(summary = "Cancel a scheduled payroll run")
    public ResponseEntity<?> cancelScheduledRun(@PathVariable Long id) {
        try {
            PayrollCalendarEntity entry = schedulingService.cancelScheduledRun(id);
            return ResponseEntity.ok(entry);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Execute a scheduled payroll run immediately.
     */
    @PostMapping("/{id}/execute")

    @Operation(summary = "Execute a scheduled payroll run now")
    public ResponseEntity<?> executeScheduledRun(@PathVariable Long id) {
        try {
            PayrollCalendarEntity entry = schedulingService.executeScheduledRun(id);
            return ResponseEntity.ok(entry);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getClass().getSimpleName() + ": " + e.getMessage()));
        }
    }

    /**
     * Dry-run preview: returns estimated data for a pay period without executing.
     */
    @GetMapping("/dry-run")

    @Operation(summary = "Preview a dry run for a pay period")
    public ResponseEntity<Map<String, Object>> getDryRunPreview(
            @RequestParam("payPeriodEndDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate payPeriodEndDate) {
        Map<String, Object> preview = schedulingService.getDryRunPreview(payPeriodEndDate);
        return ResponseEntity.ok(preview);
    }
}
