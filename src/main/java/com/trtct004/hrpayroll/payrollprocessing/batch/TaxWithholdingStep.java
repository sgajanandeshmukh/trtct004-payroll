package com.trtct004.hrpayroll.payrollprocessing.batch;

import com.trtct004.hrpayroll.payrollprocessing.service.TaxWithholdingService;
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
 * STEP-005: Tax Withholding Calculation Step.
 * Maps to PGM-008 PAYTAX — TaxWithholdingService.
 * BR-131 to BR-157: Full tax withholding cycle.
 * ALG-009 to ALG-013.
 */
@Component("taxWithholdingStepConfig")
public class TaxWithholdingStep {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final TaxWithholdingService taxWithholdingService;

    public TaxWithholdingStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            TaxWithholdingService taxWithholdingService) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.taxWithholdingService = taxWithholdingService;
    }

    @Bean
    public Step taxWithholdingStep() {
        return new StepBuilder("taxWithholdingStep", jobRepository)
                .tasklet(taxWithholdingTasklet(), transactionManager)
                .build();
    }

    private Tasklet taxWithholdingTasklet() {
        return (StepContribution contribution, ChunkContext chunkContext) -> {
            LocalDate payPeriodEndDate = (LocalDate) chunkContext.getStepContext()
                    .getJobParameters().get("payPeriodEndDate");

            // STEP-005: BR-084 — Execute tax computation
            int errorCount = taxWithholdingService.calculateAllTaxes(payPeriodEndDate);

            chunkContext.getStepContext().getStepExecution()
                    .getJobExecution().getExecutionContext()
                    .putInt("taxErrorCount", errorCount);

            return RepeatStatus.FINISHED;
        };
    }
}
