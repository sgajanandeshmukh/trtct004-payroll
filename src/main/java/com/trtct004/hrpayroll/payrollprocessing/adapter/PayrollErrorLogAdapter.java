package com.trtct004.hrpayroll.payrollprocessing.adapter;

import com.trtct004.hrpayroll.payrollprocessing.entity.PayrollErrorEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.PayrollErrorRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * TRC-087: Payroll Error Log Adapter — EXT-007
 * Writes payroll error log entries to DB-011 (PAYERR).
 * BR-103: Write error log entries from PAYVAL.
 * BR-107: C001 errors from PAYCALC.
 * BR-133: T001 errors from PAYTAX.
 * BR-169: P001 errors from PAYRPT.
 */
@Component
public class PayrollErrorLogAdapter {

    private final PayrollErrorRepository payrollErrorRepository;

    public PayrollErrorLogAdapter(PayrollErrorRepository payrollErrorRepository) {
        this.payrollErrorRepository = payrollErrorRepository;
    }

    /**
     * EXT-007: Write a payroll error log entry.
     *
     * @param employeeId  the employee associated with the error
     * @param programName the payroll program detecting the error
     * @param errorCode   error classification code
     * @param description human-readable error description
     */
    public void writePayrollErrorLog(
            String employeeId,
            String programName,
            String errorCode,
            String description) {
        PayrollErrorEntity error = PayrollErrorEntity.builder()
                .employeeId(employeeId)
                .programName(programName)
                .errorCode(errorCode)
                .errorDescription(description)
                .errorDate(LocalDate.now())
                .errorTime(LocalTime.now())
                .build();
        payrollErrorRepository.save(error);
    }
}
