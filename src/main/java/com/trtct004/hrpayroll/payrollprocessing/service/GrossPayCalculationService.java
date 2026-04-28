package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.*;
import com.trtct004.hrpayroll.payrollprocessing.repository.*;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * TRC-012, TRC-026, TRC-032, TRC-052, TRC-063, TRC-105: Gross Pay Calculation Service
 * PAYCALC — Step 2 of payroll processing cycle.
 * ALG-004: Gross Pay Calculation — Full Component Assembly
 * BR-105 to BR-130, DT-015 to DT-018, REG-006 to REG-009.
 */
@Service
public class GrossPayCalculationService {

    private final TimecardRepository timecardRepository;
    private final EmployeeRepository employeeRepository;
    private final DeductionRepository deductionRepository;
    private final PayHeaderRepository payHeaderRepository;
    private final PayrollErrorRepository payrollErrorRepository;
    private final OvertimePayCalculator overtimePayCalculator;
    private final HolidayPayCalculator holidayPayCalculator;
    private final ShiftDifferentialCalculator shiftDifferentialCalculator;
    private final DeductionCapCalculator deductionCapCalculator;

    public GrossPayCalculationService(
            TimecardRepository timecardRepository,
            EmployeeRepository employeeRepository,
            DeductionRepository deductionRepository,
            PayHeaderRepository payHeaderRepository,
            PayrollErrorRepository payrollErrorRepository,
            OvertimePayCalculator overtimePayCalculator,
            HolidayPayCalculator holidayPayCalculator,
            ShiftDifferentialCalculator shiftDifferentialCalculator,
            DeductionCapCalculator deductionCapCalculator) {
        this.timecardRepository = timecardRepository;
        this.employeeRepository = employeeRepository;
        this.deductionRepository = deductionRepository;
        this.payHeaderRepository = payHeaderRepository;
        this.payrollErrorRepository = payrollErrorRepository;
        this.overtimePayCalculator = overtimePayCalculator;
        this.holidayPayCalculator = holidayPayCalculator;
        this.shiftDifferentialCalculator = shiftDifferentialCalculator;
        this.deductionCapCalculator = deductionCapCalculator;
    }

    /**
     * Process all valid timecards for a pay period — main entry point.
     * BR-105 to BR-130: full calculation cycle.
     *
     * @param payPeriodEndDate the pay period being processed
     * @param payDate          the scheduled payment date (from PAYCL parameters)
     * @return error count (C001 errors); zero = clean run (BR-130)
     */
    @Transactional
    public int calculateRegularPay(LocalDate payPeriodEndDate, LocalDate payDate) {
        // Default payDate to today if not provided as a job parameter
        if (payDate == null) payDate = LocalDate.now();
        List<TimecardEntity> validTimecards = (payPeriodEndDate != null)
                ? timecardRepository.findByPayPeriodEndDateAndStatusOrderByEmployeeId(
                        payPeriodEndDate, TimecardStatus.VALIDATED)
                : timecardRepository.findByStatusOrderByEmployeeId(TimecardStatus.VALIDATED);

        int errorCount = 0;

        for (TimecardEntity timecard : validTimecards) {
            // BR-105: Skip Non-Valid Timecards (defensive — already filtered above)
            if (timecard.getStatus() != TimecardStatus.VALIDATED) {
                continue;
            }

            // Resolve effective pay period: use job parameter if present, else timecard's own date
            LocalDate effectivePeriod = (payPeriodEndDate != null)
                    ? payPeriodEndDate : timecard.getPayPeriodEndDate();

            // BR-106: Employee Lookup for Pay Calculation
            var empOpt = employeeRepository.findById(timecard.getEmployeeId());
            if (empOpt.isEmpty()) {
                // BR-107: Error on Employee Not Found (C001)
                writeError(timecard.getEmployeeId(), PayrollConstants.PAY_ERROR_CALC_EMP_NOT_FOUND,
                        "Employee not found during pay calc", effectivePeriod);
                errorCount++;
                continue;
            }

            EmployeeYTDEntity emp = empOpt.get();
            BigDecimal grossPay = assembleGrossPay(timecard, emp);
            BigDecimal totalDeductions = calculateDeductions(emp, grossPay);

            // BR-126: Other Hours = Holiday + Sick + Vacation
            BigDecimal otherHours = timecard.getHolidayHours()
                    .add(timecard.getSickHours())
                    .add(timecard.getVacationHours());

            // BR-127/128: Create or update Pay Header
            var payHeaderOpt = payHeaderRepository.findById(
                    new PayHeaderId(timecard.getEmployeeId(), effectivePeriod));

            PayHeaderEntity payHeader;
            if (payHeaderOpt.isEmpty()) {
                payHeader = new PayHeaderEntity();
                payHeader.setEmployeeId(emp.getEmployeeId());
                payHeader.setPayPeriodEndDate(effectivePeriod);
                payHeader.setEmployeeName(emp.getEmployeeName());
                payHeader.setDepartment(emp.getDepartmentCode());
                payHeader.setRegularHoursPaid(timecard.getRegularHours());
                payHeader.setOvertimeHoursPaid(timecard.getOvertimeHours());
                payHeader.setOtherHoursPaid(otherHours);
                payHeader.setPayRate(emp.getHourlyRate());
                payHeader.setGrossPay(grossPay);
                payHeader.setTotalDeductions(totalDeductions);
                payHeader.setPayDate(payDate);
                payHeader.setStatus(PayHeaderStatus.OPEN);
            } else {
                payHeader = payHeaderOpt.get();
                payHeader.setEmployeeName(emp.getEmployeeName());
                payHeader.setDepartment(emp.getDepartmentCode());
                payHeader.setRegularHoursPaid(timecard.getRegularHours());
                payHeader.setOvertimeHoursPaid(timecard.getOvertimeHours());
                payHeader.setOtherHoursPaid(otherHours);
                payHeader.setPayRate(emp.getHourlyRate());
                payHeader.setGrossPay(grossPay);
                payHeader.setTotalDeductions(totalDeductions);
                payHeader.setPayDate(payDate);
            }

            // BR-129: Tax fields reserved for PAYTAX (Step 3) — initialized to zero
            payHeader.setFederalTaxWithheld(BigDecimal.ZERO);
            payHeader.setStateTaxWithheld(BigDecimal.ZERO);
            payHeader.setFicaTaxWithheld(BigDecimal.ZERO);
            payHeader.setNetPay(BigDecimal.ZERO);

            // Mark status CALCULATED
            payHeader.markCalculated();
            payHeaderRepository.save(payHeader);
        }

        return errorCount;
    }

    /**
     * ALG-004: Assemble gross pay from all six components.
     * BR-108 to BR-118: component calculations.
     */
    public BigDecimal assembleGrossPay(TimecardEntity timecard, EmployeeYTDEntity emp) {
        BigDecimal payRate = emp.getHourlyRate();
        EmployeeType empType = emp.getEmploymentType();

        // Step 1: BR-108 — Regular Pay
        BigDecimal regularPay = timecard.getRegularHours()
                .multiply(payRate)
                .setScale(2, RoundingMode.HALF_UP);

        // Step 2: ALG-005 — Overtime Pay (BR-109/110/111)
        BigDecimal overtimePay = overtimePayCalculator.calculateOvertimePay(
                timecard.getOvertimeHours(), payRate, empType);

        // Step 3: ALG-006 — Holiday Pay (BR-112/113)
        BigDecimal holidayPay = holidayPayCalculator.calculateHolidayPay(
                timecard.getHolidayHours(), payRate, empType);

        // Step 4: BR-114 — Leave Pay (sick + vacation at straight rate)
        BigDecimal leavePay = timecard.getSickHours()
                .add(timecard.getVacationHours())
                .multiply(payRate)
                .setScale(2, RoundingMode.HALF_UP);

        // Step 5: ALG-007 — Shift Differential (BR-115/116/117)
        BigDecimal shiftDiff = shiftDifferentialCalculator.calculateShiftDifferential(
                regularPay, emp.getDepartmentCode());

        // Step 6: BR-118 — Assemble Gross Pay
        return regularPay.add(overtimePay).add(holidayPay).add(leavePay).add(shiftDiff)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Select pay type — determines gross pay calculation path based on employee type.
     * DT-015/DT-016: overtime and holiday multiplier selection.
     */
    public String selectPayType(EmployeeType employeeType) {
        return switch (employeeType) {
            case FULL_TIME -> "FULL_TIME_PAY";
            case PART_TIME -> "PART_TIME_PAY";
            case CONTRACTOR -> "CONTRACTOR_PAY";
        };
    }

    /**
     * Enforce pay calculation regulations.
     * REG-006 to REG-009: overtime, holiday, and shift differential compliance.
     */
    public void enforcePayCalculationRegulations(EmployeeType empType, BigDecimal overtimeHours) {
        // REG-007: Contractors must not receive overtime pay (defensive check)
        if (EmployeeType.CONTRACTOR == empType && overtimeHours.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException("REG-007: Contractor overtime pay attempted — blocked");
        }
    }

    private BigDecimal calculateDeductions(EmployeeYTDEntity emp, BigDecimal grossPay) {
        // ALG-008: Voluntary deductions with annual cap
        List<DeductionEntity> deductions = deductionRepository
                .findByEmployeeIdAndActiveIndicator(emp.getEmployeeId(), "Y");

        BigDecimal total = BigDecimal.ZERO;
        for (DeductionEntity ded : deductions) {
            BigDecimal base;
            if (PayrollConstants.DEDUCTION_TYPE_FLAT.equals(ded.getDeductionType())) {
                base = ded.getDeductionAmountOrPercent();
            } else {
                base = grossPay.multiply(ded.getDeductionAmountOrPercent())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            }
            BigDecimal finalAmt = deductionCapCalculator.applyDeductionCap(
                    base, ded.getAnnualMaximum(), ded.getYtdDeducted());
            total = total.add(finalAmt);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private void writeError(String employeeId, String code, String description, LocalDate date) {
        PayrollErrorEntity error = new PayrollErrorEntity();
        error.setEmployeeId(employeeId);
        error.setProgramName("PAYCALC");
        error.setErrorCode(code);
        error.setErrorDescription(description);
        error.setErrorDate(date);
        error.setErrorTime(LocalTime.now());
        payrollErrorRepository.save(error);
    }
}
