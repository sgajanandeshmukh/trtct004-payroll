package com.trtct004.hrpayroll.payrollprocessing.controller;

import com.trtct004.hrpayroll.payrollprocessing.dto.EmployeeDto;
import com.trtct004.hrpayroll.payrollprocessing.entity.EmployeeYTDEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.EmployeeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for employee list (payroll view).
 * GET /api/payroll/employees — list all employees
 */
@RestController
@RequestMapping("/api/payroll/employees")
@Tag(name = "Employees", description = "Employee payroll data")
public class EmployeePayrollController {

    private final EmployeeRepository employeeRepository;

    public EmployeePayrollController(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    @Operation(summary = "List employees", description = "Retrieve all employees with payroll data")
    public ResponseEntity<List<EmployeeDto>> getAllEmployees() {
        List<EmployeeDto> dtos = employeeRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private EmployeeDto toDto(EmployeeYTDEntity e) {
        EmployeeDto dto = new EmployeeDto();
        dto.setEmployeeId(e.getEmployeeId());
        dto.setEmployeeName(e.getEmployeeName());
        dto.setDepartmentCode(e.getDepartmentCode());
        dto.setEmploymentType(e.getEmploymentType() != null ? e.getEmploymentType().getLegacyCode() : "");
        dto.setEmploymentStatus(e.getEmploymentStatus());
        dto.setHireDate(e.getHireDate());
        dto.setHourlyRate(e.getHourlyRate());
        dto.setPayFrequency(e.getPayFrequency());
        dto.setYtdGross(e.getYtdGrossPay());
        dto.setYtdNetPay(e.getYtdNetPay());
        return dto;
    }
}
