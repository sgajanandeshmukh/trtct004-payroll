package com.trtct004.hrpayroll.payrollprocessing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PayHeaderDto {
    private String employeeId;
    private String employeeName;
    private String department;
    private LocalDate payPeriodEndDate;
    private LocalDate payDate;
    private BigDecimal regularHoursPaid;
    private BigDecimal overtimeHoursPaid;
    private BigDecimal payRate;
    private BigDecimal grossPay;
    private BigDecimal federalTax;
    private BigDecimal stateTax;
    private BigDecimal ficaTax;
    private BigDecimal totalDeductions;
    private BigDecimal netPay;
    private String status;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String v) { this.employeeId = v; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String v) { this.employeeName = v; }
    public String getDepartment() { return department; }
    public void setDepartment(String v) { this.department = v; }
    public LocalDate getPayPeriodEndDate() { return payPeriodEndDate; }
    public void setPayPeriodEndDate(LocalDate v) { this.payPeriodEndDate = v; }
    public LocalDate getPayDate() { return payDate; }
    public void setPayDate(LocalDate v) { this.payDate = v; }
    public BigDecimal getRegularHoursPaid() { return regularHoursPaid; }
    public void setRegularHoursPaid(BigDecimal v) { this.regularHoursPaid = v; }
    public BigDecimal getOvertimeHoursPaid() { return overtimeHoursPaid; }
    public void setOvertimeHoursPaid(BigDecimal v) { this.overtimeHoursPaid = v; }
    public BigDecimal getPayRate() { return payRate; }
    public void setPayRate(BigDecimal v) { this.payRate = v; }
    public BigDecimal getGrossPay() { return grossPay; }
    public void setGrossPay(BigDecimal v) { this.grossPay = v; }
    public BigDecimal getFederalTax() { return federalTax; }
    public void setFederalTax(BigDecimal v) { this.federalTax = v; }
    public BigDecimal getStateTax() { return stateTax; }
    public void setStateTax(BigDecimal v) { this.stateTax = v; }
    public BigDecimal getFicaTax() { return ficaTax; }
    public void setFicaTax(BigDecimal v) { this.ficaTax = v; }
    public BigDecimal getTotalDeductions() { return totalDeductions; }
    public void setTotalDeductions(BigDecimal v) { this.totalDeductions = v; }
    public BigDecimal getNetPay() { return netPay; }
    public void setNetPay(BigDecimal v) { this.netPay = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
}
