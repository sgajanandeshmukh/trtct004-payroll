package com.trtct004.hrpayroll.payrollprocessing.orchestrator;

import com.trtct004.hrpayroll.payrollprocessing.adapter.OperatorNotificationAdapter;
import com.trtct004.hrpayroll.payrollprocessing.audit.service.PayrollAuditService;
import com.trtct004.hrpayroll.payrollprocessing.repository.TimecardRepository;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardStatus;
import com.trtct004.hrpayroll.payrollprocessing.service.*;
import com.trtct004.hrpayroll.payrollprocessing.validator.TimecardValidator;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * TRC-003, TRC-005, TRC-010, TRC-024, TRC-050, TRC-070, TRC-080, TRC-101, TRC-104:
 * Payroll Job Orchestrator — maps to PGM-005 PAYCL (Payroll Processing Cycle Controller).
 *
 * BPF-002: Payroll Processing Cycle.
 * SEQ-002: Payroll batch sequence.
 * BR-071 to BR-087: Payroll cycle control flow.
 * DT-009: Run mode library selection.
 * DT-010: Payroll cycle flow control after each step.
 */
@Component
public class PayrollJobOrchestrator {

    private final TimecardValidator timecardValidator;
    private final GrossPayCalculationService grossPayCalculationService;
    private final TaxWithholdingService taxWithholdingService;
    private final PayrollPostingService payrollPostingService;
    private final OperatorNotificationAdapter operatorNotificationAdapter;
    private final TimecardRepository timecardRepository;
    private final PayrollAuditService payrollAuditService;

    public PayrollJobOrchestrator(
            TimecardValidator timecardValidator,
            GrossPayCalculationService grossPayCalculationService,
            TaxWithholdingService taxWithholdingService,
            PayrollPostingService payrollPostingService,
            OperatorNotificationAdapter operatorNotificationAdapter,
            TimecardRepository timecardRepository,
            PayrollAuditService payrollAuditService) {
        this.timecardValidator = timecardValidator;
        this.grossPayCalculationService = grossPayCalculationService;
        this.taxWithholdingService = taxWithholdingService;
        this.payrollPostingService = payrollPostingService;
        this.operatorNotificationAdapter = operatorNotificationAdapter;
        this.timecardRepository = timecardRepository;
        this.payrollAuditService = payrollAuditService;
    }

    /**
     * BPF-002: Execute the complete payroll cycle for a pay period.
     * SEQ-002: STEP-001 (init) → STEP-002 (validation) → STEP-003 (abort check) →
     *          STEP-004 (gross pay) → STEP-005 (tax) → STEP-006 (posting) → STEP-007 (cleanup).
     *
     * @param payPeriodEndDate the pay period end date
     * @param payDate          the scheduled payment date
     * @param runMode          'T' = Test (PAYTEST library), other = Production (PAYPROD library)
     * @return CycleResult with step outcomes and error counts
     */
    public CycleResult executePayrollCycle(LocalDate payPeriodEndDate, LocalDate payDate, String runMode) {
        CycleResult result = new CycleResult(payPeriodEndDate, payDate);

        try {
            // STEP-001: BR-071/072 — Library routing; BR-073–078 — file overrides
            initiateCycle(runMode, result);

            // STEP-002: BR-079 — Call Timecard Validation (PAYVAL)
            TimecardValidator.ValidationResult validationResult =
                    timecardValidator.validateTimecard(payPeriodEndDate);
            result.setValidCount(validationResult.validCount());
            result.setValidationErrorCount(validationResult.errorCount());

            // STEP-003: BR-080 — Abort when no valid timecards
            if (checkAbortConditions(validationResult, result)) {
                return result;
            }

            // BR-081: Log validation warnings to operator
            if (validationResult.returnCode() > 0) {
                operatorNotificationAdapter.sendOperatorNotification(
                        "PAYVAL WARNING: " + validationResult.errorCount() + " timecards failed validation for period " + payPeriodEndDate);
            }

            // STEP-004: BR-082 — Call Payroll Calculation (PAYCALC)
            int calcErrors = grossPayCalculationService.calculateRegularPay(payPeriodEndDate, payDate);
            result.setCalcErrorCount(calcErrors);

            // BR-083: Log calculation warnings
            if (calcErrors > 0) {
                operatorNotificationAdapter.sendOperatorNotification(
                        "PAYCALC WARNING: " + calcErrors + " employees not found during pay calculation");
            }

            // STEP-005: BR-084 — Call Tax Computation (PAYTAX)
            int taxErrors = taxWithholdingService.calculateAllTaxes(payPeriodEndDate);
            result.setTaxErrorCount(taxErrors);

            // STEP-006: BR-085 — Call Payroll Reporting/Posting (PAYRPT)
            PayrollPostingService.PostingResult postResult =
                    payrollPostingService.postPayHeader(payPeriodEndDate, payDate);
            result.setPostErrorCount(postResult.errorCount());
            result.setProcessedCount(postResult.processedCount());
            result.setGrandTotals(postResult.grandTotals());

            result.setStatus(CycleStatus.COMPLETE);
            payrollAuditService.logPayrollRun(payPeriodEndDate, payDate, runMode, "COMPLETE", "Processed: " + result.getProcessedCount());

        } catch (Exception ex) {
            // BR-086: System Failure Alert and Divert to Cleanup
            result.setStatus(CycleStatus.FAILED);
            result.setFailureMessage(ex.getMessage());
            payrollAuditService.logPayrollRun(payPeriodEndDate, payDate, runMode, "FAILED", ex.getMessage());
            operatorNotificationAdapter.sendOperatorNotification(
                    "PAYROLL CYCLE FAILURE: " + ex.getMessage());
        } finally {
            // STEP-007: BR-087 — Cleanup — Remove All File Overrides (always runs)
            executeEnvironmentCleanup(runMode, result);
        }

        return result;
    }

    /**
     * STEP-001: Initiate cycle — library routing and file override setup.
     * BR-071/072: Test vs. production library routing (DT-009).
     * BR-073–078: File override application.
     */
    public void initiateCycle(String runMode, CycleResult result) {
        String library = orchestrateBatchSequence(runMode);
        result.setSelectedLibrary(library);
        result.setStatus(CycleStatus.INITIALIZING);
    }

    /**
     * STEP-003: Check abort conditions.
     * BR-080: Abort when valid count = 0.
     * DT-010: Payroll cycle flow control.
     */
    public boolean checkAbortConditions(TimecardValidator.ValidationResult validationResult, CycleResult result) {
        return executeAbortCheck(validationResult, result);
    }

    /**
     * SEQ-002: Sequence step execution based on step dependencies.
     */
    public String sequenceSteps(int step, boolean previousStepSuccess) {
        return switch (step) {
            case 1 -> "INIT";
            case 2 -> "VALIDATION";
            case 3 -> previousStepSuccess ? "GROSS_PAY_CALC" : "ABORT";
            case 4 -> "TAX_CALC";
            case 5 -> "POSTING";
            case 6 -> "CLEANUP";
            default -> "UNKNOWN";
        };
    }

    /**
     * Decide whether to execute a step based on prior step outcome.
     * DT-010: flow control decision.
     */
    public boolean decideStepExecution(int step, CycleResult result) {
        if (step == 3 && result.getValidCount() == 0) {
            return false; // BR-080: abort
        }
        return result.getStatus() != CycleStatus.FAILED;
    }

    /**
     * DT-009: Orchestrate library routing for batch sequence.
     * BR-071: Test mode → PAYTEST; BR-072: Production → PAYPROD.
     */
    public String orchestrateBatchSequence(String runMode) {
        if ("T".equals(runMode)) {
            return "PAYTEST"; // HV-030
        }
        return "PAYPROD"; // HV-031
    }

    /**
     * Execute the abort check — BR-080.
     * Returns true if the cycle should abort (zero valid timecards).
     */
    public boolean executeAbortCheck(TimecardValidator.ValidationResult validationResult, CycleResult result) {
        if (validationResult.shouldAbort()) {
            result.setStatus(CycleStatus.ABORTED);
            operatorNotificationAdapter.sendOperatorNotification(
                    "No valid timecards — payroll run aborted for period: " + result.getPayPeriodEndDate());
            return true;
        }
        return false;
    }

    /**
     * STEP-007: Environment cleanup — remove file overrides.
     * BR-087: Always executes regardless of cycle outcome.
     */
    private void executeEnvironmentCleanup(String runMode, CycleResult result) {
        result.setCleanupExecuted(true);
        // In modernized Spring Batch context, this is handled by the job listener
        // The legacy DLTOVR (delete override) for 6 files maps to Spring Batch context cleanup
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Cycle result and status types
    // ─────────────────────────────────────────────────────────────────────────

    public enum CycleStatus {
        INITIALIZING, RUNNING, COMPLETE, ABORTED, FAILED
    }

    public static class CycleResult {
        private final LocalDate payPeriodEndDate;
        private final LocalDate payDate;
        private CycleStatus status = CycleStatus.INITIALIZING;
        private String selectedLibrary;
        private int validCount;
        private int validationErrorCount;
        private int calcErrorCount;
        private int taxErrorCount;
        private int postErrorCount;
        private int processedCount;
        private String failureMessage;
        private boolean cleanupExecuted;
        private com.trtct004.hrpayroll.payrollprocessing.service.PayrollSummaryAccumulator.GrandTotals grandTotals;

        public CycleResult(LocalDate payPeriodEndDate, LocalDate payDate) {
            this.payPeriodEndDate = payPeriodEndDate;
            this.payDate = payDate;
        }

        public LocalDate getPayPeriodEndDate() { return payPeriodEndDate; }
        public LocalDate getPayDate() { return payDate; }
        public CycleStatus getStatus() { return status; }
        public void setStatus(CycleStatus status) { this.status = status; }
        public String getSelectedLibrary() { return selectedLibrary; }
        public void setSelectedLibrary(String lib) { this.selectedLibrary = lib; }
        public int getValidCount() { return validCount; }
        public void setValidCount(int c) { this.validCount = c; }
        public int getValidationErrorCount() { return validationErrorCount; }
        public void setValidationErrorCount(int c) { this.validationErrorCount = c; }
        public int getCalcErrorCount() { return calcErrorCount; }
        public void setCalcErrorCount(int c) { this.calcErrorCount = c; }
        public int getTaxErrorCount() { return taxErrorCount; }
        public void setTaxErrorCount(int c) { this.taxErrorCount = c; }
        public int getPostErrorCount() { return postErrorCount; }
        public void setPostErrorCount(int c) { this.postErrorCount = c; }
        public int getProcessedCount() { return processedCount; }
        public void setProcessedCount(int c) { this.processedCount = c; }
        public String getFailureMessage() { return failureMessage; }
        public void setFailureMessage(String msg) { this.failureMessage = msg; }
        public boolean isCleanupExecuted() { return cleanupExecuted; }
        public void setCleanupExecuted(boolean b) { this.cleanupExecuted = b; }
        public com.trtct004.hrpayroll.payrollprocessing.service.PayrollSummaryAccumulator.GrandTotals getGrandTotals() { return grandTotals; }
        public void setGrandTotals(com.trtct004.hrpayroll.payrollprocessing.service.PayrollSummaryAccumulator.GrandTotals gt) { this.grandTotals = gt; }
    }
}
