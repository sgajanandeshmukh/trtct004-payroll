package com.trtct004.hrpayroll.payrollprocessing.adapter;

import org.springframework.stereotype.Component;

/**
 * TRC-088: Operator Notification Adapter — EXT-008
 * Sends operator notifications — replaces legacy escape/warning messages to job log.
 * BR-080: Abort message when no valid timecards.
 * BR-081: Validation warning to operator.
 * BR-083: Calculation warning to operator.
 * BR-086: System failure alert to operator.
 *
 * In the modernized system, operator messages are written to the application log
 * and may be sent via email, Slack, or PagerDuty depending on severity.
 * The specific notification channel is configured externally.
 */
@Component
public class OperatorNotificationAdapter {

    /**
     * EXT-008: Send an operator notification message.
     * Maps to legacy PAYCL escape/warning messages to job log.
     *
     * @param message the notification message text
     */
    public void sendOperatorNotification(String message) {
        // In modernized system: write to structured log; optionally publish to notification channel
        // Severity routing (INFO/WARN/ERROR) should be determined by message prefix convention
        org.slf4j.LoggerFactory.getLogger(OperatorNotificationAdapter.class)
                .warn("OPERATOR_NOTIFICATION: {}", message);
    }
}
