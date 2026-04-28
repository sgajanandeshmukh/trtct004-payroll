package com.trtct004.hrpayroll.payrollprocessing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EmployeeDto {
    private String employeeId;
    private String employeeName;
    private String departmentCode;
    private String employmentType;
    private String employmentStatus;
    private LocalDate hireDate;
    private BigDecimal hourlyRate;
    private String payFrequency;
    private BigDecimal ytdGross;
    private BigDecimal ytdNetPay;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String v) { this.employeeId = v; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String v) { this.employeeName = v; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String v) { this.departmentCode = v; }
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String v) { this.employmentType = v; }
    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String v) { this.employmentStatus = v; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate v) { this.hireDate = v; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal v) { this.hourlyRate = v; }
    public String getPayFrequency() { return payFrequency; }
    public void setPayFrequency(String v) { this.payFrequency = v; }
    public BigDecimal getYtdGross() { return ytdGross; }
    public void setYtdGross(BigDecimal v) { this.ytdGross = v; }
    public BigDecimal getYtdNetPay() { return ytdNetPay; }
    public void setYtdNetPay(BigDecimal v) { this.ytdNetPay = v; }
}
