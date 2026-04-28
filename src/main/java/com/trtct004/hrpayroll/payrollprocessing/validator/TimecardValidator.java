package com.trtct004.hrpayroll.payrollprocessing.validator;

import com.trtct004.hrpayroll.payrollprocessing.entity.*;
import com.trtct004.hrpayroll.payrollprocessing.repository.EmployeeRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.PayrollErrorRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.TimecardRepository;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.trtct004.hrpayroll.payrollprocessing.exception.TimecardStateTransitionException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * TRC-011, TRC-025, TRC-051, TRC-061, TRC-078, TRC-103: Timecard Validator
 * Implements all 9 PAYVAL validation rules (BR-088 to BR-104, PGM-006).
 *
 * DT-011: Timecard Processing Eligibility
 * DT-012: Validation Rule Matrix (New Timecards, Correct Pay Period)
 * DT-013: Timecard Outcome After Validation
 * DT-014: Return Values Passed Back to PAYCL
 *
 * REG-001 to REG-005: Regulatory compliance rules.
 */
@Component
public class TimecardValidator {

    private final EmployeeRepository employeeRepository;
    private final TimecardRepository timecardRepository;
    private final PayrollErrorRepository payrollErrorRepository;

    public TimecardValidator(
            EmployeeRepository employeeRepository,
            TimecardRepository timecardRepository,
            PayrollErrorRepository payrollErrorRepository) {
        this.employeeRepository = employeeRepository;
        this.timecardRepository = timecardRepository;
        this.payrollErrorRepository = payrollErrorRepository;
    }

    /**
     * Validate all timecards for a given pay period.
     * BR-088 to BR-104: full validation cycle.
     * DT-011: eligibility check before validation.
     *
     * @param payPeriodEndDate the pay period being processed
     * @return ValidationResult containing valid count and error count
     */
    public ValidationResult validateTimecard(LocalDate payPeriodEndDate) {
        List<TimecardEntity> newTimecards = (payPeriodEndDate != null)
                ? timecardRepository.findByPayPeriodEndDateAndStatus(payPeriodEndDate, TimecardStatus.RECEIVED)
                : timecardRepository.findByStatus(TimecardStatus.RECEIVED);

        int validCount = 0;
        int errorCount = 0;

        for (TimecardEntity timecard : newTimecards) {
            List<String> errors = new ArrayList<>();
            checkHoursBoundaries(timecard, errors);
            enforceRegulatoryConstraints(timecard, errors);
            detectDuplicates(timecard, errors);

            if (errors.isEmpty()) {
                // BR-101: Mark Timecard as Valid
                timecard.markValidated();
                timecardRepository.save(timecard);
                // BR-102: Increment Valid Count
                validCount++;
            } else {
                // BR-099: Mark Timecard as Error
                timecard.markInvalid();
                timecardRepository.save(timecard);
                // BR-103: Write Error Log Entry on Validation Failure
                for (String errorCode : errors) {
                    writeErrorLog(timecard.getEmployeeId(), errorCode, payPeriodEndDate);
                }
                // BR-100: Increment Error Count
                errorCount++;
            }
        }

        return new ValidationResult(validCount, errorCount);
    }

    /**
     * Check all hour boundary constraints for a timecard.
     * BR-090 to BR-095: employee lookup, active status, regular hours, overtime hours,
     * total hours, and leave hours validation.
     */
    public void checkHoursBoundaries(TimecardEntity timecard, List<String> errors) {
        String employeeId = timecard.getEmployeeId();

        // BR-090: Validate Employee Exists in Master
        var employeeOpt = employeeRepository.findById(employeeId);
        if (employeeOpt.isEmpty()) {
            errors.add(PayrollConstants.VAL_ERROR_EMP_NOT_FOUND);
            return; // cannot continue validation without employee record
        }

        EmployeeYTDEntity employee = employeeOpt.get();

        // BR-091: Validate Employee Is Active
        if (!employee.isActive()) {
            errors.add(PayrollConstants.VAL_ERROR_EMP_NOT_ACTIVE);
        }

        // BR-092: Validate Regular Hours Within Range (REG-001, HV-032: 0–80)
        BigDecimal regHours = timecard.getRegularHours();
        if (regHours.compareTo(BigDecimal.ZERO) < 0
                || regHours.compareTo(PayrollConstants.MAX_REGULAR_HOURS) > 0) {
            errors.add(PayrollConstants.VAL_ERROR_REG_HRS_RANGE);
        }

        // BR-093: Validate Overtime Hours Within Range (REG-002, HV-033: 0–40)
        BigDecimal otHours = timecard.getOvertimeHours();
        if (otHours.compareTo(BigDecimal.ZERO) < 0
                || otHours.compareTo(PayrollConstants.MAX_OVERTIME_HOURS) > 0) {
            errors.add(PayrollConstants.VAL_ERROR_OT_HRS_RANGE);
        }

        // BR-094: Validate Total Hours Do Not Exceed Maximum (REG-003, HV-034: 120)
        if (timecard.totalHours().compareTo(PayrollConstants.MAX_TOTAL_HOURS) > 0) {
            errors.add(PayrollConstants.VAL_ERROR_TOTAL_HRS);
        }

        // BR-095: Validate Leave Hours Are Not Negative
        if (timecard.getSickHours().compareTo(BigDecimal.ZERO) < 0
                || timecard.getVacationHours().compareTo(BigDecimal.ZERO) < 0
                || timecard.getHolidayHours().compareTo(BigDecimal.ZERO) < 0) {
            errors.add(PayrollConstants.VAL_ERROR_NEGATIVE_LEAVE);
        }

        // BR-096: Validate Timecard Has Been Approved
        if (timecard.getApprovedBy() == null || timecard.getApprovedBy().isBlank()) {
            errors.add(PayrollConstants.VAL_ERROR_NOT_APPROVED);
        }
    }

    /**
     * Detect duplicate timecards for the same employee and pay period.
     * Stub: in modernized system, composite PK enforcement prevents duplicates.
     */
    public void detectDuplicates(TimecardEntity timecard, List<String> errors) {
        // Composite primary key (employeeId + payPeriodEndDate) enforced by DB schema
        // No additional duplicate check needed at application level
    }

    /**
     * Classify a validation error into a structured error code.
     * Returns the error code string for the given condition.
     */
    public String classifyValidationError(String condition) {
        return switch (condition) {
            case "EMP_NOT_FOUND"  -> PayrollConstants.VAL_ERROR_EMP_NOT_FOUND;
            case "EMP_NOT_ACTIVE" -> PayrollConstants.VAL_ERROR_EMP_NOT_ACTIVE;
            case "REG_HRS_RANGE"  -> PayrollConstants.VAL_ERROR_REG_HRS_RANGE;
            case "OT_HRS_RANGE"   -> PayrollConstants.VAL_ERROR_OT_HRS_RANGE;
            case "TOTAL_HRS"      -> PayrollConstants.VAL_ERROR_TOTAL_HRS;
            case "NEGATIVE_LEAVE" -> PayrollConstants.VAL_ERROR_NEGATIVE_LEAVE;
            case "NOT_APPROVED"   -> PayrollConstants.VAL_ERROR_NOT_APPROVED;
            case "CONTRACTOR_OT"  -> PayrollConstants.VAL_ERROR_CONTRACTOR_OT;
            case "PT_REG_HRS"     -> PayrollConstants.VAL_ERROR_PT_REG_HRS;
            default -> "E999";
        };
    }

    /**
     * Enforce regulatory constraints for employee type.
     * BR-097: Restrict Contractor Overtime (REG-004, HV-039)
     * BR-098: Restrict Part-Time Regular Hours (REG-005, HV-040)
     */
    public void enforceRegulatoryConstraints(TimecardEntity timecard, List<String> errors) {
        var employeeOpt = employeeRepository.findById(timecard.getEmployeeId());
        if (employeeOpt.isEmpty()) {
            return; // employee not found error already added in checkHoursBoundaries
        }

        EmployeeYTDEntity employee = employeeOpt.get();

        // BR-097: Contractors cannot claim overtime (REG-004)
        if (EmployeeType.CONTRACTOR == employee.getEmploymentType()
                && timecard.getOvertimeHours().compareTo(BigDecimal.ZERO) > 0) {
            errors.add(PayrollConstants.VAL_ERROR_CONTRACTOR_OT);
        }

        // BR-098: Part-time regular hours must not exceed 40 (REG-005)
        if (EmployeeType.PART_TIME == employee.getEmploymentType()
                && timecard.getRegularHours().compareTo(PayrollConstants.PART_TIME_MAX_REGULAR_HOURS) > 0) {
            errors.add(PayrollConstants.VAL_ERROR_PT_REG_HRS);
        }
    }

    /**
     * Reject an illegal timecard state transition.
     * STM-002: enforces T-004 through T-007 legal transitions.
     */
    public void rejectIllegalTimecardTransition(
            String employeeId,
            LocalDate payPeriodEndDate,
            TimecardStatus fromState,
            TimecardStatus toState,
            String transitionId) {
        throw new TimecardStateTransitionException(transitionId, fromState, toState, employeeId, payPeriodEndDate);
    }

    private void writeErrorLog(String employeeId, String errorCode, LocalDate payPeriodEndDate) {
        // BR-103: Write error log entry
        PayrollErrorEntity error = PayrollErrorEntity.builder()
                .employeeId(employeeId)
                .programName("PAYVAL")
                .errorCode(errorCode)
                .errorDescription(resolveErrorMessage(errorCode))
                .errorDate(payPeriodEndDate)
                .errorTime(LocalTime.now())
                .build();
        payrollErrorRepository.save(error);
    }

    private String resolveErrorMessage(String errorCode) {
        return switch (errorCode) {
            case "E001" -> "Employee ID not found in master file";
            case "E002" -> "Employee is not active";
            case "E003" -> "Regular hours out of range (0-80)";
            case "E004" -> "Overtime hours out of range (0-40)";
            case "E005" -> "Total hours exceed maximum allowed (120)";
            case "E006" -> "Negative leave hours not permitted";
            case "E007" -> "Timecard has not been approved";
            case "E008" -> "Contractors cannot claim overtime hours";
            case "E009" -> "Part-time employee exceeds 40 regular hrs";
            default -> "Unknown validation error";
        };
    }

    /**
     * Encapsulates validation results returned to the payroll orchestrator.
     * DT-014: Return values passed back to PAYCL (BR-104).
     */
    public record ValidationResult(int validCount, int errorCount) {
        /** BR-104: Return code equals error count. Zero = clean run. */
        public int returnCode() { return errorCount; }

        /** BR-080: Abort condition — zero valid timecards. */
        public boolean shouldAbort() { return validCount == 0; }
    }
}
