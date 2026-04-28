package com.trtct004.hrpayroll.payrollprocessing.repository;

import com.trtct004.hrpayroll.payrollprocessing.entity.DeductionEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.DeductionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * TRC-112: Repository for DeductionEntity (DB-009 DEDMST).
 */
@Repository
public interface DeductionRepository extends JpaRepository<DeductionEntity, DeductionId> {

    /**
     * BR-119/BR-120: Find all active deductions for an employee.
     * ALG-008, ALG-015: Deduction cap evaluation.
     */
    List<DeductionEntity> findByEmployeeIdAndActiveIndicator(String employeeId, String activeIndicator);
}
