package com.trtct004.hrpayroll.payrollprocessing.batch;

import com.trtct004.hrpayroll.payrollprocessing.adapter.EnvironmentConfigAdapter;
import com.trtct004.hrpayroll.payrollprocessing.adapter.OperatorNotificationAdapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

/**
 * PayrollJobListener — Spring Batch JobExecutionListener.
 * STEP-001: Environment setup before job starts (BR-073–078).
 * STEP-007: Environment cleanup after job completes regardless of outcome (BR-087).
 *
 * Equivalent to PAYCL library routing and file override management.
 */
@Component
public class PayrollJobListener implements JobExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(PayrollJobListener.class);

    private final EnvironmentConfigAdapter environmentConfigAdapter;
    private final OperatorNotificationAdapter operatorNotificationAdapter;

    public PayrollJobListener(
            EnvironmentConfigAdapter environmentConfigAdapter,
            OperatorNotificationAdapter operatorNotificationAdapter) {
        this.environmentConfigAdapter = environmentConfigAdapter;
        this.operatorNotificationAdapter = operatorNotificationAdapter;
    }

    /**
     * STEP-001: BR-071/072 — Execute environment setup before job.
     * BR-073–078: File override setup (mapped to Spring configuration).
     */
    @Override
    public void beforeJob(JobExecution jobExecution) {
        String runMode = jobExecution.getJobParameters().getString("runMode", "P");
        EnvironmentConfigAdapter.EnvironmentConfig config =
                environmentConfigAdapter.loadEnvironmentConfig(runMode);

        // Store library name in execution context for step-level access
        jobExecution.getExecutionContext().putString("selectedLibrary", config.selectedLibrary());
        jobExecution.getExecutionContext().putString("runMode", config.runMode());

        // BR-073–078: Execute environment setup
        environmentConfigAdapter.executeEnvironmentSetup(config.selectedLibrary());

        log.info("Payroll job starting — runMode={}, library={}, period={}",
                config.runMode(), config.selectedLibrary(),
                jobExecution.getJobParameters().getString("payPeriodEndDate"));
    }

    /**
     * STEP-007: BR-087 — Execute environment cleanup — always runs.
     * Removes all file library redirects (equivalent to DLTOVR for 6 files).
     */
    @Override
    public void afterJob(JobExecution jobExecution) {
        String library = jobExecution.getExecutionContext().getString("selectedLibrary", "PAYPROD");

        // BR-087: Cleanup — Remove All File Overrides (always executes)
        environmentConfigAdapter.executeEnvironmentCleanup(library);

        String exitStatus = jobExecution.getExitStatus().getExitCode();

        if ("COMPLETED".equals(exitStatus)) {
            int processedCount = jobExecution.getExecutionContext().getInt("processedCount", 0);
            log.info("Payroll job completed successfully — {} records posted", processedCount);
        } else if ("ABORT".equals(exitStatus) || exitStatus.contains("ABORT")) {
            // BR-080: Abort notification
            operatorNotificationAdapter.sendOperatorNotification(
                    "Payroll job aborted: " + jobExecution.getExitStatus().getExitDescription());
        } else {
            // BR-086: System failure alert
            operatorNotificationAdapter.sendOperatorNotification(
                    "Payroll job failed: " + exitStatus + " — " + jobExecution.getExitStatus().getExitDescription());
        }

        log.info("Payroll job finished — status={}, cleanup executed for library={}",
                exitStatus, library);
    }
}
