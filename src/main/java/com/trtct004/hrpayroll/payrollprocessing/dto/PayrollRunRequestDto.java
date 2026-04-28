package com.trtct004.hrpayroll.payrollprocessing.dto;

import java.time.LocalDate;

public class PayrollRunRequestDto {
    private LocalDate payPeriodEndDate;
    private LocalDate payDate;
    private String runMode = "P"; // P=Production, T=Test

    public LocalDate getPayPeriodEndDate() { return payPeriodEndDate; }
    public void setPayPeriodEndDate(LocalDate d) { this.payPeriodEndDate = d; }
    public LocalDate getPayDate() { return payDate; }
    public void setPayDate(LocalDate d) { this.payDate = d; }
    public String getRunMode() { return runMode; }
    public void setRunMode(String m) { this.runMode = m; }
}
