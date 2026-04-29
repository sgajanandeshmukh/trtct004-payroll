package com.trtct004.hrpayroll.payrollprocessing.controller;

import com.trtct004.hrpayroll.payrollprocessing.dto.PayHeaderDto;
import com.trtct004.hrpayroll.payrollprocessing.entity.PayHeaderEntity;
import com.trtct004.hrpayroll.payrollprocessing.repository.PayHeaderRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for viewing payroll results (pay headers).
 * GET /api/payroll/results — list all pay headers
 */
@RestController
@RequestMapping("/api/payroll/results")
@Tag(name = "Pay Results", description = "Payroll calculation results")
public class PayHeaderController {

    private final PayHeaderRepository payHeaderRepository;

    public PayHeaderController(PayHeaderRepository payHeaderRepository) {
        this.payHeaderRepository = payHeaderRepository;
    }

    @GetMapping
    @Operation(summary = "List pay results", description = "Retrieve all payroll pay header results")
    public ResponseEntity<List<PayHeaderDto>> getAllPayHeaders() {
        List<PayHeaderDto> dtos = payHeaderRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    private PayHeaderDto toDto(PayHeaderEntity e) {
        PayHeaderDto dto = new PayHeaderDto();
        dto.setEmployeeId(e.getEmployeeId());
        dto.setEmployeeName(e.getEmployeeName());
        dto.setDepartment(e.getDepartment());
        dto.setPayPeriodEndDate(e.getPayPeriodEndDate());
        dto.setPayDate(e.getPayDate());
        dto.setRegularHoursPaid(e.getRegularHoursPaid());
        dto.setOvertimeHoursPaid(e.getOvertimeHoursPaid());
        dto.setPayRate(e.getPayRate());
        dto.setGrossPay(e.getGrossPay());
        dto.setFederalTax(e.getFederalTaxWithheld());
        dto.setStateTax(e.getStateTaxWithheld());
        dto.setFicaTax(e.getFicaTaxWithheld());
        dto.setTotalDeductions(e.getTotalDeductions());
        dto.setNetPay(e.getNetPay());
        dto.setStatus(e.getStatus().name());
        return dto;
    }
}
