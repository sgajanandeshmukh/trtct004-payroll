package com.trtct004.hrpayroll.payrollprocessing.repository;

import com.trtct004.hrpayroll.payrollprocessing.entity.EmployeeYTDEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * TRC-109: Repository for EmployeeYTDEntity (DB-006 EMPMST).
 * PII: employeeName and hireDate — access controls must be enforced at service layer.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<EmployeeYTDEntity, String> {

    /**
     * BR-090/BR-091: Validate employee exists and is active.
     */
    Optional<EmployeeYTDEntity> findByEmployeeIdAndEmploymentStatus(String employeeId, String status);
}
