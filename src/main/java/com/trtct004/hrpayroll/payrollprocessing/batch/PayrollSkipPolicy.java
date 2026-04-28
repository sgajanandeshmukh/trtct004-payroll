package com.trtct004.hrpayroll.payrollprocessing.batch;

import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.stereotype.Component;

/**
 * PayrollSkipPolicy — Spring Batch SkipPolicy for payroll error handling.
 * Determines which exceptions should be skipped vs. cause step failure.
 *
 * BR-107: C001 (employee not found during PAYCALC) — skip and continue
 * BR-133: T001 (employee not found during PAYTAX) — skip and continue
 * BR-169: P001 (employee not found during PAYRPT) — skip and continue
 * BR-155: Net pay negative — skip and continue (floor applied)
 */
@Component
public class PayrollSkipPolicy implements SkipPolicy {

    /**
     * Determine if an exception should be skipped.
     * Employee-not-found and net-pay-negative are treated as skippable business errors
     * (they are logged to PAYERR and processing continues for other records).
     * System exceptions are not skipped and cause step failure.
     *
     * @param t         the exception that occurred
     * @param skipCount number of items skipped so far in this step
     * @return true if the exception should be skipped; false if it should fail the step
     */
    @Override
    public boolean shouldSkip(Throwable t, long skipCount) {
        // Business validation exceptions — skip and log (C001, T001, P001)
        if (t instanceof IllegalStateException) {
            // Employee not found or similar business data errors are handled inline
            // by service methods; should not reach here in normal flow
            return skipCount < 100; // safety cap to prevent infinite skip loop
        }

        // State transition exceptions should not be silently skipped
        if (t instanceof com.trtct004.hrpayroll.payrollprocessing.exception.TimecardStateTransitionException
                || t instanceof com.trtct004.hrpayroll.payrollprocessing.exception.PayHeaderStateTransitionException) {
            return false; // fail the step — illegal state transitions indicate data integrity issues
        }

        // All other exceptions fail the step
        return false;
    }
}
