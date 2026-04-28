package com.trtct004.hrpayroll.payrollprocessing.adapter;

import com.trtct004.hrpayroll.payrollprocessing.entity.EmployeeYTDEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.EmployeeRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * TRC-085: Employee Master Adapter — EXT-005
 * Loads employee master data from DB-006 (EMPMST).
 * PII: employeeName and hireDate require data classification controls.
 */
@Component
public class EmployeeMasterAdapter {

    private final EmployeeRepository employeeRepository;

    public EmployeeMasterAdapter(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * EXT-005: Load all employee master data.
     * Used for batch initialization and reporting.
     * PII access controls: restrict to authorized payroll users only.
     */
    public List<EmployeeYTDEntity> loadEmployeeMasterData() {
        return employeeRepository.findAll();
    }
}
