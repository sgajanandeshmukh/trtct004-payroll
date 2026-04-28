package com.trtct004.hrpayroll.payrollprocessing.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Composite primary key for TimecardEntity.
 * DB-007: Primary key = Employee ID (TMEMID) + Pay Period End Date (TMPERD)
 */
public class TimecardId implements Serializable {
    private String employeeId;
    private LocalDate payPeriodEndDate;

    public TimecardId() {}

    public TimecardId(String employeeId, LocalDate payPeriodEndDate) {
        this.employeeId = employeeId;
        this.payPeriodEndDate = payPeriodEndDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimecardId)) return false;
        TimecardId that = (TimecardId) o;
        return Objects.equals(employeeId, that.employeeId) && Objects.equals(payPeriodEndDate, that.payPeriodEndDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId, payPeriodEndDate);
    }
}
