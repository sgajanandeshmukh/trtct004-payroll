package com.trtct004.hrpayroll.payrollprocessing.repository;

import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardId;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * TRC-110: Repository for TimecardEntity (DB-007 TMCARD).
 */
@Repository
public interface TimecardRepository extends JpaRepository<TimecardEntity, TimecardId> {

    /**
     * BR-088/BR-089: Find timecards with RECEIVED status for a given pay period.
     * Only 'N' status timecards for the correct period enter validation.
     */
    List<TimecardEntity> findByPayPeriodEndDateAndStatus(LocalDate payPeriodEndDate, TimecardStatus status);

    /** Find all timecards with a given status — used when no pay period parameter is provided. */
    List<TimecardEntity> findByStatus(TimecardStatus status);

    /** Find all timecards by status ordered by employeeId — used when no pay period parameter is provided. */
    List<TimecardEntity> findByStatusOrderByEmployeeId(TimecardStatus status);

    /**
     * BR-105: Find validated timecards for a given pay period (for PAYCALC).
     */
    List<TimecardEntity> findByPayPeriodEndDateAndStatusOrderByEmployeeId(LocalDate payPeriodEndDate, TimecardStatus status);

    /** Count valid timecards for pay period — BR-080 abort check. */
    long countByPayPeriodEndDateAndStatus(LocalDate payPeriodEndDate, TimecardStatus status);
}
