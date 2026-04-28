package com.trtct004.hrpayroll.payrollprocessing.adapter;

import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.TimecardRepository;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * TRC-086: Timecard Input Adapter — EXT-006
 * Ingests timecard feed from DB-007 (TMCARD).
 * BR-088/089: Timecard eligibility filtering.
 */
@Component
public class TimecardInputAdapter {

    private final TimecardRepository timecardRepository;

    public TimecardInputAdapter(TimecardRepository timecardRepository) {
        this.timecardRepository = timecardRepository;
    }

    /**
     * EXT-006: Ingest timecard feed for a given pay period.
     * Returns only RECEIVED (New) timecards for the specified period.
     * BR-088: Skip already-processed timecards.
     * BR-089: Skip wrong-period timecards.
     */
    public List<TimecardEntity> ingestTimecardFeed(LocalDate payPeriodEndDate) {
        return timecardRepository.findByPayPeriodEndDateAndStatus(
                payPeriodEndDate, TimecardStatus.RECEIVED);
    }
}
