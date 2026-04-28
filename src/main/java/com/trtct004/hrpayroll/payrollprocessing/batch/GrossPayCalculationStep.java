package com.trtct004.hrpayroll.payrollprocessing.batch;

import com.trtct004.hrpayroll.payrollprocessing.service.GrossPayCalculationService;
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
 * STEP-004: Gross Pay Calculation Step.
 * Maps to PGM-007 PAYCALC — GrossPayCalculationService.
 * BR-105 to BR-130: Full gross pay calculation cycle.
 * ALG-004 to ALG-008.
 */
@Component("grossPayCalculationStepConfig")
public class GrossPayCalculationStep {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final GrossPayCalculationService grossPayCalculationService;

    public GrossPayCalculationStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            GrossPayCalculationService grossPayCalculationService) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.grossPayCalculationService = grossPayCalculationService;
    }

    @Bean
    public Step grossPayCalculationStep() {
        return new StepBuilder("grossPayCalculationStep", jobRepository)
                .tasklet(grossPayCalculationTasklet(), transactionManager)
                .build();
    }

    private Tasklet grossPayCalculationTasklet() {
        return (StepContribution contribution, ChunkContext chunkContext) -> {
            LocalDate payPeriodEndDate = (LocalDate) chunkContext.getStepContext()
                    .getJobParameters().get("payPeriodEndDate");
            LocalDate payDate = (LocalDate) chunkContext.getStepContext()
                    .getJobParameters().get("payDate");

            // STEP-004: BR-082 — Execute gross pay calculation
            int errorCount = grossPayCalculationService.calculateRegularPay(payPeriodEndDate, payDate);

            chunkContext.getStepContext().getStepExecution()
                    .getJobExecution().getExecutionContext()
                    .putInt("calcErrorCount", errorCount);

            return RepeatStatus.FINISHED;
        };
    }
}
