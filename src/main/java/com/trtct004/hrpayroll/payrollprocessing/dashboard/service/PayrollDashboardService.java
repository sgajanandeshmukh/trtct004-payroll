package com.trtct004.hrpayroll.payrollprocessing.dashboard.service;

import com.trtct004.hrpayroll.payrollprocessing.dashboard.dto.DashboardSummaryDto;
import com.trtct004.hrpayroll.payrollprocessing.dashboard.dto.DashboardSummaryDto.DepartmentCostDto;
import com.trtct004.hrpayroll.payrollprocessing.dashboard.dto.DashboardSummaryDto.KpiDto;
import com.trtct004.hrpayroll.payrollprocessing.entity.EmployeeYTDEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderStatus;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayrollErrorEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.EmployeeRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.PayHeaderRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.PayrollErrorRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.TimecardRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * FR-P01: Dashboard Service.
 * Provides aggregated payroll metrics for the dashboard UI.
 */
@Service
public class PayrollDashboardService {

    private final EmployeeRepository employeeRepository;
    private final TimecardRepository timecardRepository;
    private final PayHeaderRepository payHeaderRepository;
    private final PayrollErrorRepository payrollErrorRepository;

    public PayrollDashboardService(EmployeeRepository employeeRepository,
                                   TimecardRepository timecardRepository,
                                   PayHeaderRepository payHeaderRepository,
                                   PayrollErrorRepository payrollErrorRepository) {
        this.employeeRepository = employeeRepository;
        this.timecardRepository = timecardRepository;
        this.payHeaderRepository = payHeaderRepository;
        this.payrollErrorRepository = payrollErrorRepository;
    }

    /**
     * Build the full dashboard summary.
     */
    public DashboardSummaryDto getDashboardSummary() {
        List<EmployeeYTDEntity> allEmployees = employeeRepository.findAll();
        List<TimecardEntity> allTimecards = timecardRepository.findAll();
        List<PayHeaderEntity> postedHeaders = payHeaderRepository.findByStatusOrderByDepartment(PayHeaderStatus.POSTED);
        List<PayrollErrorEntity> allErrors = payrollErrorRepository.findAll();

        // Active employee count
        long activeCount = allEmployees.stream()
                .filter(e -> "A".equals(e.getEmploymentStatus()))
                .count();

        // Timecard status breakdown
        Map<String, Long> timecardBreakdown = allTimecards.stream()
                .collect(Collectors.groupingBy(
                        tc -> tc.getStatus().name(),
                        Collectors.counting()));

        // KPIs from POSTED pay headers
        KpiDto kpis = buildKpis(postedHeaders);

        // Department costs from POSTED pay headers
        List<DepartmentCostDto> departmentCosts = buildDepartmentCosts(postedHeaders);

        // Recent errors (last 5, sorted by date desc then id desc)
        List<Map<String, Object>> recentErrors = buildRecentErrors(allErrors);

        // Health score: 100 - (errorCount * 5), clamped to [0, 100]
        int healthScore = Math.max(0, Math.min(100, 100 - (allErrors.size() * 5)));

        // Last run: most recent pay header by payDate
        String lastRunDate = null;
        String lastRunStatus = null;
        List<PayHeaderEntity> allHeaders = payHeaderRepository.findAll();
        Optional<PayHeaderEntity> mostRecent = allHeaders.stream()
                .filter(h -> h.getPayDate() != null)
                .max(Comparator.comparing(PayHeaderEntity::getPayDate));
        if (mostRecent.isPresent()) {
            lastRunDate = mostRecent.get().getPayDate().toString();
            lastRunStatus = mostRecent.get().getStatus().name();
        }

        return DashboardSummaryDto.builder()
                .activeEmployeeCount((int) activeCount)
                .totalEmployeeCount(allEmployees.size())
                .timecardStatusBreakdown(timecardBreakdown)
                .kpis(kpis)
                .departmentCosts(departmentCosts)
                .recentErrors(recentErrors)
                .healthScore(healthScore)
                .lastRunDate(lastRunDate)
                .lastRunStatus(lastRunStatus)
                .build();
    }

    private KpiDto buildKpis(List<PayHeaderEntity> postedHeaders) {
        BigDecimal totalGross = postedHeaders.stream()
                .map(PayHeaderEntity::getGrossPay)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalNet = postedHeaders.stream()
                .map(PayHeaderEntity::getNetPay)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalTax = postedHeaders.stream()
                .map(h -> h.getFederalTaxWithheld()
                        .add(h.getStateTaxWithheld())
                        .add(h.getFicaTaxWithheld()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDeductions = postedHeaders.stream()
                .map(PayHeaderEntity::getTotalDeductions)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return KpiDto.builder()
                .totalGrossPay(totalGross)
                .totalNetPay(totalNet)
                .totalTax(totalTax)
                .totalDeductions(totalDeductions)
                .build();
    }

    private List<DepartmentCostDto> buildDepartmentCosts(List<PayHeaderEntity> postedHeaders) {
        Map<String, List<PayHeaderEntity>> byDepartment = postedHeaders.stream()
                .collect(Collectors.groupingBy(
                        h -> h.getDepartment() != null ? h.getDepartment() : "UNKNOWN"));

        return byDepartment.entrySet().stream()
                .map(entry -> {
                    List<PayHeaderEntity> deptHeaders = entry.getValue();
                    BigDecimal grossPay = deptHeaders.stream()
                            .map(PayHeaderEntity::getGrossPay)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal netPay = deptHeaders.stream()
                            .map(PayHeaderEntity::getNetPay)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    int headcount = (int) deptHeaders.stream()
                            .map(PayHeaderEntity::getEmployeeId)
                            .distinct()
                            .count();
                    return DepartmentCostDto.builder()
                            .department(entry.getKey())
                            .grossPay(grossPay)
                            .netPay(netPay)
                            .headcount(headcount)
                            .build();
                })
                .sorted(Comparator.comparing(DepartmentCostDto::getDepartment))
                .collect(Collectors.toList());
    }

    private List<Map<String, Object>> buildRecentErrors(List<PayrollErrorEntity> allErrors) {
        return allErrors.stream()
                .sorted(Comparator.comparing(PayrollErrorEntity::getErrorDate, Comparator.reverseOrder())
                        .thenComparing(PayrollErrorEntity::getId, Comparator.reverseOrder()))
                .limit(5)
                .map(err -> {
                    Map<String, Object> errorMap = new LinkedHashMap<>();
                    errorMap.put("id", err.getId());
                    errorMap.put("employeeId", err.getEmployeeId());
                    errorMap.put("programName", err.getProgramName());
                    errorMap.put("errorCode", err.getErrorCode());
                    errorMap.put("errorDescription", err.getErrorDescription());
                    errorMap.put("errorDate", err.getErrorDate() != null ? err.getErrorDate().toString() : null);
                    errorMap.put("errorTime", err.getErrorTime() != null ? err.getErrorTime().toString() : null);
                    return errorMap;
                })
                .collect(Collectors.toList());
    }
}
