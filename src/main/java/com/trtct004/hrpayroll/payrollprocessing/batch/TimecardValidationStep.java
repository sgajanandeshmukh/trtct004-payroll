package com.trtct004.hrpayroll.payrollprocessing.batch;

import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardStatus;
import com.trtct004.hrpayroll.payrollprocessing.repository.TimecardRepository;
import com.trtct004.hrpayroll.payrollprocessing.validator.TimecardValidator;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;

/**
 * STEP-002: Timecard Validation Step.
 * Maps to PGM-006 PAYVAL — TimecardValidator.
 * BR-088 to BR-104: Full timecard validation cycle.
 * STEP-003: Abort check — if valid count = 0, job execution is stopped (BR-080).
 */
@Component("timecardValidationStepConfig")
public class TimecardValidationStep {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final TimecardValidator timecardValidator;
    private final TimecardRepository timecardRepository;

    public TimecardValidationStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            TimecardValidator timecardValidator,
            TimecardRepository timecardRepository) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.timecardValidator = timecardValidator;
        this.timecardRepository = timecardRepository;
    }

    @Bean
    public Step timecardValidationStep() {
        return new StepBuilder("timecardValidationStep", jobRepository)
                .tasklet(timecardValidationTasklet(), transactionManager)
                .build();
    }

    private Tasklet timecardValidationTasklet() {
        return (StepContribution contribution, ChunkContext chunkContext) -> {
            LocalDate payPeriodEndDate = (LocalDate) chunkContext.getStepContext()
                    .getJobParameters().get("payPeriodEndDate");

            // STEP-002: BR-079 — Execute validation
            TimecardValidator.ValidationResult result = timecardValidator.validateTimecard(payPeriodEndDate);

            // Store results in execution context for subsequent steps
            chunkContext.getStepContext().getStepExecution()
                    .getJobExecution().getExecutionContext()
                    .putInt("validCount", result.validCount());
            chunkContext.getStepContext().getStepExecution()
                    .getJobExecution().getExecutionContext()
                    .putInt("validationErrorCount", result.errorCount());

            // STEP-003: BR-080 — Abort if no valid timecards
            if (result.shouldAbort()) {
                // Signal abort to job listener via execution context
                chunkContext.getStepContext().getStepExecution()
                        .getJobExecution().getExecutionContext()
                        .putString("abortReason", "No valid timecards found");
                contribution.setExitStatus(
                    new org.springframework.batch.core.ExitStatus("ABORT", "No valid timecards — payroll run aborted")
                );
            }

            return RepeatStatus.FINISHED;
        };
    }
}
