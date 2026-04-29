package com.trtct004.hrpayroll.payrollprocessing.analytics.service;

import com.trtct004.hrpayroll.payrollprocessing.analytics.dto.DepartmentComparisonDto;
import com.trtct004.hrpayroll.payrollprocessing.analytics.dto.ErrorRateDto;
import com.trtct004.hrpayroll.payrollprocessing.analytics.dto.LaborCostTrendDto;
import com.trtct004.hrpayroll.payrollprocessing.analytics.dto.OvertimeAnalysisDto;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderStatus;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayrollErrorEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.PayHeaderRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.PayrollErrorRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.TimecardRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * FR-P05: Payroll Analytics Service.
 * Provides labor cost trends, department comparisons, overtime analysis,
 * error rate analysis, and CSV export capabilities.
 */
@Service
public class PayrollAnalyticsService {

    private final PayHeaderRepository payHeaderRepository;
    private final PayrollErrorRepository payrollErrorRepository;
    private final TimecardRepository timecardRepository;

    public PayrollAnalyticsService(PayHeaderRepository payHeaderRepository,
                                   PayrollErrorRepository payrollErrorRepository,
                                   TimecardRepository timecardRepository) {
        this.payHeaderRepository = payHeaderRepository;
        this.payrollErrorRepository = payrollErrorRepository;
        this.timecardRepository = timecardRepository;
    }

    /**
     * Get labor cost trends grouped by pay period end date from all POSTED pay headers.
     */
    public List<LaborCostTrendDto> getLaborCostTrends() {
        List<PayHeaderEntity> postedHeaders = payHeaderRepository.findByStatusOrderByDepartment(PayHeaderStatus.POSTED);

        Map<LocalDate, List<PayHeaderEntity>> byPeriod = postedHeaders.stream()
                .collect(Collectors.groupingBy(PayHeaderEntity::getPayPeriodEndDate));

        return byPeriod.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    List<PayHeaderEntity> headers = entry.getValue();
                    BigDecimal totalGross = headers.stream()
                            .map(PayHeaderEntity::getGrossPay)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalNet = headers.stream()
                            .map(PayHeaderEntity::getNetPay)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalTax = headers.stream()
                            .map(h -> h.getFederalTaxWithheld()
                                    .add(h.getStateTaxWithheld())
                                    .add(h.getFicaTaxWithheld()))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    int employeeCount = (int) headers.stream()
                            .map(PayHeaderEntity::getEmployeeId)
                            .distinct()
                            .count();

                    return LaborCostTrendDto.builder()
                            .period(entry.getKey().toString())
                            .totalGrossPay(totalGross)
                            .totalNetPay(totalNet)
                            .totalTax(totalTax)
                            .employeeCount(employeeCount)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Get department comparison for a specific pay period end date from POSTED pay headers.
     */
    public List<DepartmentComparisonDto> getDepartmentComparison(LocalDate periodEnd) {
        List<PayHeaderEntity> headers = (periodEnd != null)
                ? payHeaderRepository.findByPayPeriodEndDateAndStatusOrderByDepartment(periodEnd, PayHeaderStatus.POSTED)
                : payHeaderRepository.findByStatusOrderByDepartment(PayHeaderStatus.POSTED);

        Map<String, List<PayHeaderEntity>> byDepartment = headers.stream()
                .collect(Collectors.groupingBy(
                        h -> h.getDepartment() != null ? h.getDepartment() : "UNKNOWN"));

        return byDepartment.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    List<PayHeaderEntity> deptHeaders = entry.getValue();
                    BigDecimal grossPay = deptHeaders.stream()
                            .map(PayHeaderEntity::getGrossPay)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal netPay = deptHeaders.stream()
                            .map(PayHeaderEntity::getNetPay)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalTax = deptHeaders.stream()
                            .map(h -> h.getFederalTaxWithheld()
                                    .add(h.getStateTaxWithheld())
                                    .add(h.getFicaTaxWithheld()))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    int headcount = (int) deptHeaders.stream()
                            .map(PayHeaderEntity::getEmployeeId)
                            .distinct()
                            .count();

                    return DepartmentComparisonDto.builder()
                            .department(entry.getKey())
                            .grossPay(grossPay)
                            .netPay(netPay)
                            .totalTax(totalTax)
                            .headcount(headcount)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Get overtime analysis aggregated by department from all POSTED pay headers.
     * Calculates overtime cost as overtimeHoursPaid * payRate * 1.5 (standard OT multiplier).
     */
    public List<OvertimeAnalysisDto> getOvertimeAnalysis() {
        List<PayHeaderEntity> postedHeaders = payHeaderRepository.findByStatusOrderByDepartment(PayHeaderStatus.POSTED);

        Map<String, List<PayHeaderEntity>> byDepartment = postedHeaders.stream()
                .filter(h -> h.getOvertimeHoursPaid() != null
                        && h.getOvertimeHoursPaid().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.groupingBy(
                        h -> h.getDepartment() != null ? h.getDepartment() : "UNKNOWN"));

        return byDepartment.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    List<PayHeaderEntity> deptHeaders = entry.getValue();
                    BigDecimal totalOtHours = deptHeaders.stream()
                            .map(PayHeaderEntity::getOvertimeHoursPaid)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalOtCost = deptHeaders.stream()
                            .map(h -> h.getOvertimeHoursPaid()
                                    .multiply(h.getPayRate())
                                    .multiply(new BigDecimal("1.5"))
                                    .setScale(2, RoundingMode.HALF_UP))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    int employeeCount = (int) deptHeaders.stream()
                            .map(PayHeaderEntity::getEmployeeId)
                            .distinct()
                            .count();

                    return OvertimeAnalysisDto.builder()
                            .department(entry.getKey())
                            .totalOvertimeHours(totalOtHours)
                            .totalOvertimeCost(totalOtCost)
                            .employeeCount(employeeCount)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Get error rates grouped by error date with program name breakdown.
     */
    public List<ErrorRateDto> getErrorRates() {
        List<PayrollErrorEntity> allErrors = payrollErrorRepository.findAll();

        Map<LocalDate, List<PayrollErrorEntity>> byDate = allErrors.stream()
                .collect(Collectors.groupingBy(PayrollErrorEntity::getErrorDate));

        return byDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    List<PayrollErrorEntity> dateErrors = entry.getValue();
                    Map<String, Integer> byProgram = dateErrors.stream()
                            .collect(Collectors.groupingBy(
                                    PayrollErrorEntity::getProgramName,
                                    Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));

                    return ErrorRateDto.builder()
                            .period(entry.getKey().toString())
                            .totalErrors(dateErrors.size())
                            .byProgram(byProgram)
                            .build();
                })
                .collect(Collectors.toList());
    }

    /**
     * Export all pay headers for a given period as CSV.
     * Includes all financial fields for reporting purposes.
     */
    public String exportPayrollCsv(LocalDate periodEnd) {
        List<PayHeaderEntity> headers = payHeaderRepository
                .findByPayPeriodEndDateAndStatusOrderByDepartment(periodEnd, PayHeaderStatus.POSTED);

        // If no POSTED headers, include all headers for the period
        if (headers.isEmpty()) {
            headers = payHeaderRepository.findAll().stream()
                    .filter(h -> periodEnd.equals(h.getPayPeriodEndDate()))
                    .sorted(Comparator.comparing(h -> h.getDepartment() != null ? h.getDepartment() : ""))
                    .collect(Collectors.toList());
        }

        StringBuilder csv = new StringBuilder();
        csv.append("Employee ID,Employee Name,Department,Pay Period End,Pay Date,")
                .append("Regular Hours,Overtime Hours,Pay Rate,Gross Pay,")
                .append("Federal Tax,State Tax,FICA Tax,Total Deductions,Net Pay,Status\n");

        for (PayHeaderEntity h : headers) {
            csv.append(escapeCsv(h.getEmployeeId())).append(",");
            csv.append(escapeCsv(h.getEmployeeName())).append(",");
            csv.append(escapeCsv(h.getDepartment())).append(",");
            csv.append(h.getPayPeriodEndDate()).append(",");
            csv.append(h.getPayDate()).append(",");
            csv.append(h.getRegularHoursPaid()).append(",");
            csv.append(h.getOvertimeHoursPaid()).append(",");
            csv.append(h.getPayRate()).append(",");
            csv.append(h.getGrossPay()).append(",");
            csv.append(h.getFederalTaxWithheld()).append(",");
            csv.append(h.getStateTaxWithheld()).append(",");
            csv.append(h.getFicaTaxWithheld()).append(",");
            csv.append(h.getTotalDeductions()).append(",");
            csv.append(h.getNetPay()).append(",");
            csv.append(h.getStatus().name()).append("\n");
        }

        return csv.toString();
    }

    /**
     * Escape a CSV field value: wrap in quotes if it contains comma, quote, or newline.
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
