package com.trtct004.hrpayroll.payrollprocessing.controller;

import com.trtct004.hrpayroll.payrollprocessing.repository.PayrollErrorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST controller for payroll error log.
 * GET /api/payroll/errors — list all payroll errors
 */
@RestController
@RequestMapping("/api/payroll/errors")
@Tag(name = "Error Log", description = "Payroll processing error log")
public class PayrollErrorController {

    private final PayrollErrorRepository payrollErrorRepository;

    public PayrollErrorController(PayrollErrorRepository payrollErrorRepository) {
        this.payrollErrorRepository = payrollErrorRepository;
    }

    @GetMapping
    @Operation(summary = "List errors", description = "Retrieve all payroll processing errors")
    public ResponseEntity<List<Map<String, Object>>> getAllErrors() {
        List<Map<String, Object>> errors = payrollErrorRepository.findAll().stream()
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", e.getId() != null ? e.getId() : 0L);
                    m.put("employeeId", e.getEmployeeId());
                    m.put("programName", e.getProgramName());
                    m.put("errorCode", e.getErrorCode());
                    m.put("errorDescription", e.getErrorDescription() != null ? e.getErrorDescription() : "");
                    m.put("errorDate", e.getErrorDate() != null ? e.getErrorDate().toString() : "");
                    m.put("errorTime", e.getErrorTime() != null ? e.getErrorTime().toString() : "");
                    return m;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(errors);
    }
}
