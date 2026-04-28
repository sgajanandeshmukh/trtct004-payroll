package com.trtct004.hrpayroll.payrollprocessing.entity;

import com.trtct004.hrpayroll.payrollprocessing.exception.TimecardStateTransitionException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * STM-002: Timecard Processing Status State Machine.
 * Enforces legal transitions T-004 through T-007 for TimecardStatus.
 *
 * Legal transitions:
 *   T-004: RECEIVED  → VALIDATED  (BR-101, HV-037)
 *   T-005: RECEIVED  → INVALID    (BR-099, HV-036)
 *   T-006: VALIDATED → CALCULATED (PAYCALC, HV-056)
 *   T-007: CALCULATED → POSTED    (PAYRPT, HV-072)
 */
@Component
public class TimecardStateMachine {

    private static final Map<TimecardStatus, Set<TimecardStatus>> LEGAL_TRANSITIONS;

    static {
        LEGAL_TRANSITIONS = new EnumMap<>(TimecardStatus.class);
        LEGAL_TRANSITIONS.put(TimecardStatus.RECEIVED,
                EnumSet.of(TimecardStatus.VALIDATED, TimecardStatus.INVALID));
        LEGAL_TRANSITIONS.put(TimecardStatus.VALIDATED,
                EnumSet.of(TimecardStatus.CALCULATED));
        LEGAL_TRANSITIONS.put(TimecardStatus.CALCULATED,
                EnumSet.of(TimecardStatus.POSTED));
        LEGAL_TRANSITIONS.put(TimecardStatus.INVALID,
                EnumSet.noneOf(TimecardStatus.class)); // terminal — requires manual correction
        LEGAL_TRANSITIONS.put(TimecardStatus.POSTED,
                EnumSet.noneOf(TimecardStatus.class)); // terminal
    }

    /**
     * Validate and execute a state transition on a timecard entity.
     * Throws TimecardStateTransitionException if the transition is not legal.
     */
    public void transition(TimecardEntity entity, TimecardStatus targetStatus, String transitionId) {
        TimecardStatus current = entity.getStatus();
        Set<TimecardStatus> allowed = LEGAL_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(TimecardStatus.class));

        if (!allowed.contains(targetStatus)) {
            throw new TimecardStateTransitionException(
                    transitionId, current, targetStatus,
                    entity.getEmployeeId(), entity.getPayPeriodEndDate());
        }
        entity.setStatus(targetStatus);
    }

    public boolean isLegalTransition(TimecardStatus from, TimecardStatus to) {
        return LEGAL_TRANSITIONS.getOrDefault(from, EnumSet.noneOf(TimecardStatus.class)).contains(to);
    }
}
