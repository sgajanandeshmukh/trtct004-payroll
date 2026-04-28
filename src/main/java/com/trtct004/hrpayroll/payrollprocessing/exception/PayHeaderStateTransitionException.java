package com.trtct004.hrpayroll.payrollprocessing.exception;

import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderStatus;

import java.time.LocalDate;

/**
 * Thrown when an illegal STM-003 pay header state transition is attempted.
 */
public class PayHeaderStateTransitionException extends RuntimeException {

    private final String transitionId;
    private final PayHeaderStatus fromState;
    private final PayHeaderStatus toState;
    private final String employeeId;
    private final LocalDate payPeriodEndDate;

    public PayHeaderStateTransitionException(
            String transitionId,
            PayHeaderStatus fromState,
            PayHeaderStatus toState,
            String employeeId,
            LocalDate payPeriodEndDate) {
        super(String.format(
                "Illegal pay header state transition [%s]: cannot transition from %s to %s for employee '%s' period '%s'",
                transitionId, fromState, toState, employeeId, payPeriodEndDate));
        this.transitionId = transitionId;
        this.fromState = fromState;
        this.toState = toState;
        this.employeeId = employeeId;
        this.payPeriodEndDate = payPeriodEndDate;
    }

    public String getTransitionId() { return transitionId; }
    public PayHeaderStatus getFromState() { return fromState; }
    public PayHeaderStatus getToState() { return toState; }
    public String getEmployeeId() { return employeeId; }
    public LocalDate getPayPeriodEndDate() { return payPeriodEndDate; }
}
