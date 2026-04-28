package com.trtct004.hrpayroll.payrollprocessing.repository;

import com.trtct004.hrpayroll.payrollprocessing.entity.PayrollErrorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * TRC-114: Repository for PayrollErrorEntity (DB-011 PAYERR).
 * Write-only within payroll processing scope; read by operator review.
 */
@Repository
public interface PayrollErrorRepository extends JpaRepository<PayrollErrorEntity, Long> {

    /** Find all errors for a given employee and date — operator review query. */
    List<PayrollErrorEntity> findByEmployeeIdAndErrorDate(String employeeId, LocalDate errorDate);

    /** Find errors by error code for a given run date — operational reporting. */
    List<PayrollErrorEntity> findByErrorCodeAndErrorDate(String errorCode, LocalDate errorDate);
}
