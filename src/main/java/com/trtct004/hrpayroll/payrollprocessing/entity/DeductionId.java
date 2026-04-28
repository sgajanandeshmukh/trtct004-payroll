package com.trtct004.hrpayroll.payrollprocessing.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Composite primary key for DeductionEntity.
 * DB-009: Primary key = Employee ID (DDEMID) + Deduction Code (DDCODE)
 */
public class DeductionId implements Serializable {
    private String employeeId;
    private String deductionCode;

    public DeductionId() {}

    public DeductionId(String employeeId, String deductionCode) {
        this.employeeId = employeeId;
        this.deductionCode = deductionCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeductionId)) return false;
        DeductionId that = (DeductionId) o;
        return Objects.equals(employeeId, that.employeeId) && Objects.equals(deductionCode, that.deductionCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId, deductionCode);
    }
}
