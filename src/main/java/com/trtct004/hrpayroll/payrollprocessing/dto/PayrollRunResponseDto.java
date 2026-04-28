package com.trtct004.hrpayroll.payrollprocessing.dto;

import java.time.LocalDate;

public class PayrollRunResponseDto {
    private String status;
    private LocalDate payPeriodEndDate;
    private LocalDate payDate;
    private int validCount;
    private int validationErrorCount;
    private int calcErrorCount;
    private int taxErrorCount;
    private int postErrorCount;
    private int processedCount;
    private String failureMessage;
    private double totalGrossPay;
    private double totalNetPay;
    private double totalTax;

    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public LocalDate getPayPeriodEndDate() { return payPeriodEndDate; }
    public void setPayPeriodEndDate(LocalDate d) { this.payPeriodEndDate = d; }
    public LocalDate getPayDate() { return payDate; }
    public void setPayDate(LocalDate d) { this.payDate = d; }
    public int getValidCount() { return validCount; }
    public void setValidCount(int c) { this.validCount = c; }
    public int getValidationErrorCount() { return validationErrorCount; }
    public void setValidationErrorCount(int c) { this.validationErrorCount = c; }
    public int getCalcErrorCount() { return calcErrorCount; }
    public void setCalcErrorCount(int c) { this.calcErrorCount = c; }
    public int getTaxErrorCount() { return taxErrorCount; }
    public void setTaxErrorCount(int c) { this.taxErrorCount = c; }
    public int getPostErrorCount() { return postErrorCount; }
    public void setPostErrorCount(int c) { this.postErrorCount = c; }
    public int getProcessedCount() { return processedCount; }
    public void setProcessedCount(int c) { this.processedCount = c; }
    public String getFailureMessage() { return failureMessage; }
    public void setFailureMessage(String m) { this.failureMessage = m; }
    public double getTotalGrossPay() { return totalGrossPay; }
    public void setTotalGrossPay(double v) { this.totalGrossPay = v; }
    public double getTotalNetPay() { return totalNetPay; }
    public void setTotalNetPay(double v) { this.totalNetPay = v; }
    public double getTotalTax() { return totalTax; }
    public void setTotalTax(double v) { this.totalTax = v; }
}
