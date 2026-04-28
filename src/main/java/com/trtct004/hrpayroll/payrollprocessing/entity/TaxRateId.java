package com.trtct004.hrpayroll.payrollprocessing.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Composite primary key for TaxRateEntity.
 * DB-008: Primary key = Tax Type + Filing Status + Low Bracket Amount
 */
public class TaxRateId implements Serializable {
    private String taxType;
    private String filingStatus;
    private BigDecimal lowBracketAmount;

    public TaxRateId() {}

    public TaxRateId(String taxType, String filingStatus, BigDecimal lowBracketAmount) {
        this.taxType = taxType;
        this.filingStatus = filingStatus;
        this.lowBracketAmount = lowBracketAmount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaxRateId)) return false;
        TaxRateId that = (TaxRateId) o;
        return Objects.equals(taxType, that.taxType) && Objects.equals(filingStatus, that.filingStatus)
                && Objects.equals(lowBracketAmount, that.lowBracketAmount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taxType, filingStatus, lowBracketAmount);
    }
}
