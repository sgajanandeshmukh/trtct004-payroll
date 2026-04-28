package com.trtct004.hrpayroll.payrollprocessing.repository;

import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderId;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * TRC-113: Repository for PayHeaderEntity (DB-010 PAYHDR).
 */
@Repository
public interface PayHeaderRepository extends JpaRepository<PayHeaderEntity, PayHeaderId> {

    /**
     * BR-131 / BR-158: Find Calculated pay headers for a given pay period.
     * PAYTAX and PAYRPT filter on status = CALCULATED.
     * HV-075: Records ordered by department for PAYRPT department break logic.
     */
    List<PayHeaderEntity> findByPayPeriodEndDateAndStatusOrderByDepartment(
            LocalDate payPeriodEndDate,
            PayHeaderStatus status);

    /**
     * Count Calculated pay headers for abort check (BR-080).
     */
    long countByPayPeriodEndDateAndStatus(LocalDate payPeriodEndDate, PayHeaderStatus status);

    /** Find all pay headers with a given status — used when no pay period parameter is provided. */
    List<PayHeaderEntity> findByStatusOrderByDepartment(PayHeaderStatus status);
}
