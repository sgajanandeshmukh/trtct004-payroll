package com.trtct004.hrpayroll.payrollprocessing.batch;

import com.trtct004.hrpayroll.payrollprocessing.entity.*;
import com.trtct004.hrpayroll.payrollprocessing.service.*;
import com.trtct004.hrpayroll.payrollprocessing.validator.TimecardValidator;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * PayrollBatchJobConfig — Spring Batch 5 Job Configuration.
 * JOB-001: Payroll Processing Cycle (PGM-005 PAYCL).
 *
 * Step mapping:
 *   STEP-001: Environment setup (EnvironmentConfigAdapter — BR-073–078)
 *   STEP-002: Timecard validation (PAYVAL — BR-088–104)
 *   STEP-003: Abort check — zero valid timecards (BR-080)
 *   STEP-004: Gross pay calculation (PAYCALC — BR-105–130)
 *   STEP-005: Tax withholding calculation (PAYTAX — BR-131–157)
 *   STEP-006: Payroll posting (PAYRPT — BR-158–186)
 *   STEP-007: Environment cleanup (EnvironmentConfigAdapter — BR-087)
 *
 * BPF-002, SEQ-002.
 */
@Configuration
public class PayrollBatchJobConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final TimecardValidationStep timecardValidationStep;
    private final GrossPayCalculationStep grossPayCalculationStep;
    private final TaxWithholdingStep taxWithholdingStep;
    private final PayrollPostingStep payrollPostingStep;
    private final PayrollJobListener payrollJobListener;

    public PayrollBatchJobConfig(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            TimecardValidationStep timecardValidationStep,
            GrossPayCalculationStep grossPayCalculationStep,
            TaxWithholdingStep taxWithholdingStep,
            PayrollPostingStep payrollPostingStep,
            PayrollJobListener payrollJobListener) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.timecardValidationStep = timecardValidationStep;
        this.grossPayCalculationStep = grossPayCalculationStep;
        this.taxWithholdingStep = taxWithholdingStep;
        this.payrollPostingStep = payrollPostingStep;
        this.payrollJobListener = payrollJobListener;
    }

    /**
     * JOB-001: Payroll Processing Cycle Job.
     * SEQ-002: STEP-002 → STEP-003 (abort) → STEP-004 → STEP-005 → STEP-006.
     * STEP-001 and STEP-007 handled by PayrollJobListener.
     */
    @Bean
    public Job payrollJob() {
        return new JobBuilder("payrollProcessingJob", jobRepository)
                .listener(payrollJobListener)
                // STEP-002: Timecard validation
                .start(timecardValidationStep.timecardValidationStep())
                // STEP-004: Gross pay calculation (conditional on valid timecards)
                .next(grossPayCalculationStep.grossPayCalculationStep())
                // STEP-005: Tax withholding
                .next(taxWithholdingStep.taxWithholdingStep())
                // STEP-006: Payroll posting
                .next(payrollPostingStep.payrollPostingStep())
                .build();
    }
}
