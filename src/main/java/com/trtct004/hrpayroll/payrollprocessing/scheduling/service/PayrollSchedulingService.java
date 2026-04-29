package com.trtct004.hrpayroll.payrollprocessing.scheduling.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardStatus;
import com.trtct004.hrpayroll.payrollprocessing.orchestrator.PayrollJobOrchestrator;
import com.trtct004.hrpayroll.payrollprocessing.repository.EmployeeRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.TimecardRepository;
import com.trtct004.hrpayroll.payrollprocessing.scheduling.entity.PayrollCalendarEntity;
import com.trtct004.hrpayroll.payrollprocessing.scheduling.repository.PayrollCalendarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * FR-P04: Payroll Scheduling Service.
 * Manages scheduling, cancellation, execution, and preview of payroll runs.
 */
@Service
public class PayrollSchedulingService {

    private final PayrollCalendarRepository calendarRepository;
    private final PayrollJobOrchestrator orchestrator;
    private final TimecardRepository timecardRepository;
    private final EmployeeRepository employeeRepository;

    public PayrollSchedulingService(PayrollCalendarRepository calendarRepository,
                                    PayrollJobOrchestrator orchestrator,
                                    TimecardRepository timecardRepository,
                                    EmployeeRepository employeeRepository) {
        this.calendarRepository = calendarRepository;
        this.orchestrator = orchestrator;
        this.timecardRepository = timecardRepository;
        this.employeeRepository = employeeRepository;
    }

    /**
     * Schedule a new payroll run.
     * Checks for duplicate entries by payPeriodEnd and runMode before saving.
     *
     * @throws IllegalArgumentException if a run already exists for the given period and mode
     */
    @Transactional
    public PayrollCalendarEntity scheduleRun(LocalDate payPeriodEnd,
                                              LocalDate payDate,
                                              String runMode,
                                              String notes,
                                              String scheduledBy) {
        if (calendarRepository.existsByPayPeriodEndAndRunMode(payPeriodEnd, runMode)) {
            throw new IllegalArgumentException(
                    "A payroll run is already scheduled for period ending " + payPeriodEnd
                            + " with run mode " + runMode);
        }

        PayrollCalendarEntity entry = PayrollCalendarEntity.builder()
                .payPeriodEnd(payPeriodEnd)
                .payDate(payDate)
                .runMode(runMode != null ? runMode : "P")
                .status("SCHEDULED")
                .scheduledBy(scheduledBy)
                .scheduledAt(LocalDateTime.now())
                .notes(notes)
                .build();

        return calendarRepository.save(entry);
    }

    /**
     * Cancel a scheduled payroll run by setting its status to CANCELLED.
     *
     * @throws NoSuchElementException if the calendar entry does not exist
     * @throws IllegalStateException  if the entry is not in SCHEDULED status
     */
    @Transactional
    public PayrollCalendarEntity cancelScheduledRun(Long id) {
        PayrollCalendarEntity entry = calendarRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Calendar entry not found: " + id));

        if (!"SCHEDULED".equals(entry.getStatus())) {
            throw new IllegalStateException(
                    "Cannot cancel entry with status " + entry.getStatus() + "; only SCHEDULED entries can be cancelled");
        }

        entry.setStatus("CANCELLED");
        return calendarRepository.save(entry);
    }

    /**
     * Execute a scheduled payroll run immediately.
     * Invokes the PayrollJobOrchestrator and records the result on the calendar entry.
     *
     * @throws NoSuchElementException if the calendar entry does not exist
     * @throws IllegalStateException  if the entry is not in SCHEDULED status
     */
    public PayrollCalendarEntity executeScheduledRun(Long id) {
        PayrollCalendarEntity entry = calendarRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Calendar entry not found: " + id));

        if (!"SCHEDULED".equals(entry.getStatus())) {
            throw new IllegalStateException(
                    "Cannot execute entry with status " + entry.getStatus() + "; only SCHEDULED entries can be executed");
        }

        entry.setStatus("IN_PROGRESS");
        entry.setExecutedAt(LocalDateTime.now());
        calendarRepository.saveAndFlush(entry);

        PayrollJobOrchestrator.CycleResult result = orchestrator.executePayrollCycle(
                entry.getPayPeriodEnd(),
                entry.getPayDate(),
                entry.getRunMode());

        entry.setResultStatus(result.getStatus().name());
        entry.setProcessedCount(result.getProcessedCount());
        int totalErrors = result.getValidationErrorCount()
                + result.getCalcErrorCount()
                + result.getTaxErrorCount()
                + result.getPostErrorCount();
        entry.setErrorCount(totalErrors);
        entry.setStatus("COMPLETED");

        return calendarRepository.saveAndFlush(entry);
    }

    /**
     * Get all upcoming (SCHEDULED) payroll runs.
     */
    public List<PayrollCalendarEntity> getUpcomingRuns() {
        return calendarRepository.findByStatusOrderByPayPeriodEndAsc("SCHEDULED");
    }

    /**
     * Get all calendar entries, ordered by pay period end date descending.
     */
    public List<PayrollCalendarEntity> getAllCalendarEntries() {
        return calendarRepository.findAllByOrderByPayPeriodEndDesc();
    }

    /**
     * Dry-run preview: returns estimated data without executing the payroll cycle.
     * Provides timecard status counts, active employee count, and estimated totals.
     */
    public Map<String, Object> getDryRunPreview(LocalDate payPeriodEnd) {
        Map<String, Object> preview = new LinkedHashMap<>();

        // Timecard counts by status for the given period
        Map<String, Long> timecardByStatus = new LinkedHashMap<>();
        for (TimecardStatus status : TimecardStatus.values()) {
            long count = timecardRepository.countByPayPeriodEndDateAndStatus(payPeriodEnd, status);
            timecardByStatus.put(status.name(), count);
        }
        preview.put("timecardsByStatus", timecardByStatus);

        // Total timecards for this period
        long totalTimecards = timecardByStatus.values().stream().mapToLong(Long::longValue).sum();
        preview.put("totalTimecards", totalTimecards);

        // Active employee count
        long activeEmployees = employeeRepository.findAll().stream()
                .filter(e -> "A".equals(e.getEmploymentStatus()))
                .count();
        preview.put("activeEmployeeCount", activeEmployees);

        // Validated timecards ready for processing
        List<TimecardEntity> validatedTimecards = timecardRepository
                .findByPayPeriodEndDateAndStatus(payPeriodEnd, TimecardStatus.VALIDATED);
        preview.put("validatedTimecardCount", validatedTimecards.size());

        // Received timecards pending validation
        List<TimecardEntity> receivedTimecards = timecardRepository
                .findByPayPeriodEndDateAndStatus(payPeriodEnd, TimecardStatus.RECEIVED);
        preview.put("receivedTimecardCount", receivedTimecards.size());

        // Estimated processable count (validated + received that would be validated)
        preview.put("estimatedProcessableCount", validatedTimecards.size() + receivedTimecards.size());

        preview.put("payPeriodEnd", payPeriodEnd.toString());
        preview.put("previewGeneratedAt", LocalDateTime.now().toString());

        return preview;
    }
}
