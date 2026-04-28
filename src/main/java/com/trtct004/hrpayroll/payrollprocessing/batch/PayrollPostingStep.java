package com.trtct004.hrpayroll.payrollprocessing.batch;

import com.trtct004.hrpayroll.payrollprocessing.service.PayrollPostingService;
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
 * STEP-006: Payroll Posting Step.
 * Maps to PGM-009 PAYRPT — PayrollPostingService.
 * BR-158 to BR-186: Full payroll posting cycle.
 * ALG-014 to ALG-016.
 */
@Component("payrollPostingStepConfig")
public class PayrollPostingStep {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final PayrollPostingService payrollPostingService;

    public PayrollPostingStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            PayrollPostingService payrollPostingService) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.payrollPostingService = payrollPostingService;
    }

    @Bean
    public Step payrollPostingStep() {
        return new StepBuilder("payrollPostingStep", jobRepository)
                .tasklet(payrollPostingTasklet(), transactionManager)
                .build();
    }

    private Tasklet payrollPostingTasklet() {
        return (StepContribution contribution, ChunkContext chunkContext) -> {
            LocalDate payPeriodEndDate = (LocalDate) chunkContext.getStepContext()
                    .getJobParameters().get("payPeriodEndDate");
            LocalDate payDate = (LocalDate) chunkContext.getStepContext()
                    .getJobParameters().get("payDate");

            // STEP-006: BR-085 — Execute payroll posting
            PayrollPostingService.PostingResult result =
                    payrollPostingService.postPayHeader(payPeriodEndDate, payDate);

            chunkContext.getStepContext().getStepExecution()
                    .getJobExecution().getExecutionContext()
                    .putInt("postErrorCount", result.errorCount());
            chunkContext.getStepContext().getStepExecution()
                    .getJobExecution().getExecutionContext()
                    .putInt("processedCount", result.processedCount());

            return RepeatStatus.FINISHED;
        };
    }
}
