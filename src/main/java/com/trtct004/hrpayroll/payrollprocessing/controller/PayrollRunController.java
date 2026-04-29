package com.trtct004.hrpayroll.payrollprocessing.controller;

import com.trtct004.hrpayroll.payrollprocessing.dto.PayrollRunRequestDto;
import com.trtct004.hrpayroll.payrollprocessing.dto.PayrollRunResponseDto;
import com.trtct004.hrpayroll.payrollprocessing.orchestrator.PayrollJobOrchestrator;
import com.trtct004.hrpayroll.payrollprocessing.service.PayrollSummaryAccumulator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * REST controller for triggering payroll runs and viewing run status.
 * POST /api/payroll/run  — trigger a full payroll cycle
 */
@RestController
@RequestMapping("/api/payroll")
@Tag(name = "Payroll Run", description = "Trigger and monitor payroll processing cycles")
public class PayrollRunController {

    private final PayrollJobOrchestrator orchestrator;

    public PayrollRunController(PayrollJobOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping("/run")
    @Operation(summary = "Run payroll", description = "Trigger a full payroll processing cycle for the specified pay period")
    public ResponseEntity<PayrollRunResponseDto> runPayroll(@RequestBody PayrollRunRequestDto request) {
        LocalDate periodEnd = request.getPayPeriodEndDate();
        LocalDate payDate = request.getPayDate() != null ? request.getPayDate() : LocalDate.now();
        String runMode = request.getRunMode() != null ? request.getRunMode() : "P";

        PayrollJobOrchestrator.CycleResult result =
                orchestrator.executePayrollCycle(periodEnd, payDate, runMode);

        PayrollRunResponseDto response = new PayrollRunResponseDto();
        response.setStatus(result.getStatus().name());
        response.setPayPeriodEndDate(result.getPayPeriodEndDate());
        response.setPayDate(result.getPayDate());
        response.setValidCount(result.getValidCount());
        response.setValidationErrorCount(result.getValidationErrorCount());
        response.setCalcErrorCount(result.getCalcErrorCount());
        response.setTaxErrorCount(result.getTaxErrorCount());
        response.setPostErrorCount(result.getPostErrorCount());
        response.setProcessedCount(result.getProcessedCount());
        response.setFailureMessage(result.getFailureMessage());

        if (result.getGrandTotals() != null) {
            PayrollSummaryAccumulator.GrandTotals gt = result.getGrandTotals();
            response.setTotalGrossPay(gt.getGrossPay() != null ? gt.getGrossPay().doubleValue() : 0);
            response.setTotalNetPay(gt.getNetPay() != null ? gt.getNetPay().doubleValue() : 0);
            response.setTotalTax(gt.getFederalTax() != null ? gt.getFederalTax().doubleValue() : 0);
        }

        return ResponseEntity.ok(response);
    }
}
