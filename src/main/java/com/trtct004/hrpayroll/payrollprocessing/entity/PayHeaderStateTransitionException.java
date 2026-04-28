package com.trtct004.hrpayroll.payrollprocessing.entity;

import java.time.LocalDate;

/**
 * Thrown when an invalid state transition is attempted on a PayHeaderEntity (STM-003).
 */
public class PayHeaderStateTransitionException extends RuntimeException {

    public PayHeaderStateTransitionException(String transitionCode,
                                              PayHeaderStatus currentStatus,
                                              PayHeaderStatus targetStatus,
                                              String employeeId,
                                              LocalDate payPeriodEndDate) {
        super(String.format("Invalid state transition %s: cannot move from %s to %s for employee [%s], period ending [%s]",
                transitionCode, currentStatus, targetStatus, employeeId, payPeriodEndDate));
    }
}
