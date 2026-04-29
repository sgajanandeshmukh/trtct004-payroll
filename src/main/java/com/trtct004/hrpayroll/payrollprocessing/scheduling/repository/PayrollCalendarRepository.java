package com.trtct004.hrpayroll.payrollprocessing.scheduling.repository;

import com.trtct004.hrpayroll.payrollprocessing.scheduling.entity.PayrollCalendarEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * FR-P04: Repository for PayrollCalendarEntity.
 */
@Repository
public interface PayrollCalendarRepository extends JpaRepository<PayrollCalendarEntity, Long> {

    /**
     * Find all scheduled runs ordered by pay period end date ascending.
     */
    List<PayrollCalendarEntity> findByStatusOrderByPayPeriodEndAsc(String status);

    /**
     * Check if a run already exists for a given pay period end date and run mode.
     */
    boolean existsByPayPeriodEndAndRunMode(LocalDate payPeriodEnd, String runMode);

    /**
     * Find all calendar entries ordered by pay period end date descending.
     */
    List<PayrollCalendarEntity> findAllByOrderByPayPeriodEndDesc();
}
