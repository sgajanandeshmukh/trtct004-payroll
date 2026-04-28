package com.trtct004.hrpayroll.payrollprocessing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TimecardDto {
    private String employeeId;
    private String employeeName;
    private LocalDate payPeriodEndDate;
    private BigDecimal regularHours;
    private BigDecimal overtimeHours;
    private BigDecimal holidayHours;
    private BigDecimal sickHours;
    private BigDecimal vacationHours;
    private String status;
    private String approvedBy;

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String v) { this.employeeId = v; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String v) { this.employeeName = v; }
    public LocalDate getPayPeriodEndDate() { return payPeriodEndDate; }
    public void setPayPeriodEndDate(LocalDate v) { this.payPeriodEndDate = v; }
    public BigDecimal getRegularHours() { return regularHours; }
    public void setRegularHours(BigDecimal v) { this.regularHours = v; }
    public BigDecimal getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(BigDecimal v) { this.overtimeHours = v; }
    public BigDecimal getHolidayHours() { return holidayHours; }
    public void setHolidayHours(BigDecimal v) { this.holidayHours = v; }
    public BigDecimal getSickHours() { return sickHours; }
    public void setSickHours(BigDecimal v) { this.sickHours = v; }
    public BigDecimal getVacationHours() { return vacationHours; }
    public void setVacationHours(BigDecimal v) { this.vacationHours = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String v) { this.approvedBy = v; }
}
