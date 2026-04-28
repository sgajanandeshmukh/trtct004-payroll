package com.trtct004.hrpayroll.payrollprocessing.entity;

import com.trtct004.hrpayroll.payrollprocessing.exception.PayHeaderStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * STM-003: Pay Header Lifecycle State Machine.
 * Enforces legal transitions T-007 through T-011 for PayHeaderStatus.
 *
 * Legal transitions:
 *   T-007: OPEN        → CALCULATING
 *   T-008: CALCULATING → CALCULATED  (PAYCALC — BR-127/128, HV-056)
 *   T-009: CALCULATED  → POSTING
 *   T-010: POSTING     → POSTED      (PAYRPT — BR-183, HV-072)
 *   T-011: POSTED      → CLOSED
 */
@Component
public class PayHeaderStateMachine {

    private static final Map<PayHeaderStatus, Set<PayHeaderStatus>> LEGAL_TRANSITIONS;

    static {
        LEGAL_TRANSITIONS = new EnumMap<>(PayHeaderStatus.class);
        LEGAL_TRANSITIONS.put(PayHeaderStatus.OPEN,
                EnumSet.of(PayHeaderStatus.CALCULATING, PayHeaderStatus.CALCULATED));
        LEGAL_TRANSITIONS.put(PayHeaderStatus.CALCULATING,
                EnumSet.of(PayHeaderStatus.CALCULATED));
        LEGAL_TRANSITIONS.put(PayHeaderStatus.CALCULATED,
                EnumSet.of(PayHeaderStatus.POSTING, PayHeaderStatus.POSTED));
        LEGAL_TRANSITIONS.put(PayHeaderStatus.POSTING,
                EnumSet.of(PayHeaderStatus.POSTED));
        LEGAL_TRANSITIONS.put(PayHeaderStatus.POSTED,
                EnumSet.of(PayHeaderStatus.CLOSED));
        LEGAL_TRANSITIONS.put(PayHeaderStatus.CLOSED,
                EnumSet.noneOf(PayHeaderStatus.class)); // terminal
    }

    /**
     * Validate and execute a state transition on a pay header entity.
     * Throws PayHeaderStateTransitionException if the transition is not legal.
     */
    public void transition(PayHeaderEntity entity, PayHeaderStatus targetStatus, String transitionId) {
        PayHeaderStatus current = entity.getStatus();
        Set<PayHeaderStatus> allowed = LEGAL_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(PayHeaderStatus.class));

        if (!allowed.contains(targetStatus)) {
            throw new PayHeaderStateTransitionException(
                    transitionId, current, targetStatus,
                    entity.getEmployeeId(), entity.getPayPeriodEndDate());
        }
        entity.setStatus(targetStatus);
    }

    public boolean isLegalTransition(PayHeaderStatus from, PayHeaderStatus to) {
        return LEGAL_TRANSITIONS.getOrDefault(from, EnumSet.noneOf(PayHeaderStatus.class)).contains(to);
    }
}
