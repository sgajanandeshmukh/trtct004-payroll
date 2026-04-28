package com.trtct004.hrpayroll.payrollprocessing.service;

import com.trtct004.hrpayroll.payrollprocessing.entity.EmployeeYTDEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayrollErrorEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.EmployeeRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.PayrollErrorRepository;
import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

/**
 * TRC-044: Employee YTD Service
 * ALG-016: Year-to-Date Accumulator Update (Employee Master — Six Financial Fields)
 *
 * BR-168: Employee Lookup for Year-to-Date Update
 * BR-169: Error on Employee Not Found During Posting (P001)
 * BR-170: Update Employee YTD Gross Pay
 * BR-171: Update Employee YTD Federal Tax
 * BR-172: Update Employee YTD State Tax
 * BR-173: Update Employee YTD FICA
 * BR-174: Update Employee YTD Net Pay
 * BR-175: Update Employee YTD Deductions
 * BR-176: Update Employee Last Pay Date
 *
 * REG-018: YTD accumulators are source of record for W-2 preparation.
 * REG-019: YTD reset must occur before first payroll of new calendar year.
 */
@Service
public class EmployeeYTDService {

    private final EmployeeRepository employeeRepository;
    private final PayrollErrorRepository payrollErrorRepository;

    public EmployeeYTDService(
            EmployeeRepository employeeRepository,
            PayrollErrorRepository payrollErrorRepository) {
        this.employeeRepository = employeeRepository;
        this.payrollErrorRepository = payrollErrorRepository;
    }

    /**
     * ALG-016: Update all six YTD accumulators and last pay date for an employee.
     *
     * @param payHeader the pay header with period amounts
     * @param payDate   the actual pay date from PAYCL parameters
     * @return true if update succeeded; false if employee not found (P001 logged)
     */
    public boolean updateEmployeeYTD(PayHeaderEntity payHeader, LocalDate payDate) {
        String employeeId = payHeader.getEmployeeId();

        // BR-168: Employee Lookup for Year-to-Date Update
        Optional<EmployeeYTDEntity> empOpt = employeeRepository.findById(employeeId);

        if (empOpt.isEmpty()) {
            // BR-169: Error on Employee Not Found During Posting
            PayrollErrorEntity error = PayrollErrorEntity.builder()
                    .employeeId(employeeId)
                    .programName(PayrollConstants.PAYRPT_PROGRAM_NAME)
                    .errorCode(PayrollConstants.POST_ERROR_EMP_NOT_FOUND)
                    .errorDescription("Employee not found during posting")
                    .errorDate(payDate)
                    .errorTime(LocalTime.now())
                    .build();
            payrollErrorRepository.save(error);
            return false;
        }

        EmployeeYTDEntity emp = empOpt.get();

        // BR-170: Update Employee YTD Gross Pay (REG-018)
        emp.setYtdGrossPay(emp.getYtdGrossPay().add(payHeader.getGrossPay()));

        // BR-171: Update Employee YTD Federal Tax (REG-018)
        emp.setYtdFederalTax(emp.getYtdFederalTax().add(payHeader.getFederalTaxWithheld()));

        // BR-172: Update Employee YTD State Tax (REG-018)
        emp.setYtdStateTax(emp.getYtdStateTax().add(payHeader.getStateTaxWithheld()));

        // BR-173: Update Employee YTD FICA (REG-018)
        emp.setYtdFica(emp.getYtdFica().add(payHeader.getFicaTaxWithheld()));

        // BR-174: Update Employee YTD Net Pay (REG-018)
        emp.setYtdNetPay(emp.getYtdNetPay().add(payHeader.getNetPay()));

        // BR-175: Update Employee YTD Deductions (REG-018)
        emp.setYtdDeductions(emp.getYtdDeductions().add(payHeader.getTotalDeductions()));

        // BR-176: Update Employee Last Pay Date
        emp.setLastPayDate(payDate);

        employeeRepository.save(emp);
        return true;
    }
}
