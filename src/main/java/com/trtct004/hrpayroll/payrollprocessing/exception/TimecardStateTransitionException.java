package com.trtct004.hrpayroll.payrollprocessing.exception;

import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardStatus;

import java.time.LocalDate;

/**
 * Thrown when an illegal STM-002 timecard state transition is attempted.
 */
public class TimecardStateTransitionException extends RuntimeException {

    private final String transitionId;
    private final TimecardStatus fromState;
    private final TimecardStatus toState;
    private final String employeeId;
    private final LocalDate payPeriodEndDate;

    public TimecardStateTransitionException(
            String transitionId,
            TimecardStatus fromState,
            TimecardStatus toState,
            String employeeId,
            LocalDate payPeriodEndDate) {
        super(String.format(
                "Illegal timecard state transition [%s]: cannot transition from %s to %s for employee '%s' period '%s'",
                transitionId, fromState, toState, employeeId, payPeriodEndDate));
        this.transitionId = transitionId;
        this.fromState = fromState;
        this.toState = toState;
        this.employeeId = employeeId;
        this.payPeriodEndDate = payPeriodEndDate;
    }

    public String getTransitionId() { return transitionId; }
    public TimecardStatus getFromState() { return fromState; }
    public TimecardStatus getToState() { return toState; }
    public String getEmployeeId() { return employeeId; }
    public LocalDate getPayPeriodEndDate() { return payPeriodEndDate; }
}
