package com.trtct004.hrpayroll.payrollprocessing.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Composite primary key for PayHeaderEntity.
 * DB-010: Primary key = Employee ID (PHEMID) + Pay Period End Date (PHPERD)
 */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Getter
public class PayHeaderId implements Serializable {
    private String employeeId;
    private LocalDate payPeriodEndDate;
}
