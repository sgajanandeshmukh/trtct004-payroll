package com.trtct004.hrpayroll.payrollprocessing.controller;

import com.trtct004.hrpayroll.payrollprocessing.dto.TimecardDto;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardEntity;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardId;
import com.trtct004.hrpayroll.payrollprocessing.entity.TimecardStatus;
import com.trtct004.hrpayroll.payrollprocessing.repository.EmployeeRepository;
import com.trtct004.hrpayroll.payrollprocessing.repository.TimecardRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for timecard management.
 * GET  /api/payroll/timecards       — list all timecards
 * POST /api/payroll/timecards       — submit a new timecard
 * DELETE /api/payroll/timecards/{employeeId}/{period} — delete a timecard
 */
@RestController
@RequestMapping("/api/payroll/timecards")
@CrossOrigin(origins = "*")
public class TimecardController {

    private final TimecardRepository timecardRepository;
    private final EmployeeRepository employeeRepository;

    public TimecardController(TimecardRepository timecardRepository, EmployeeRepository employeeRepository) {
        this.timecardRepository = timecardRepository;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public ResponseEntity<List<TimecardDto>> getAllTimecards() {
        List<TimecardDto> dtos = timecardRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping
    public ResponseEntity<TimecardDto> submitTimecard(@RequestBody TimecardDto dto) {
        TimecardEntity entity = new TimecardEntity();
        entity.setEmployeeId(dto.getEmployeeId());
        entity.setPayPeriodEndDate(dto.getPayPeriodEndDate());
        entity.setRegularHours(dto.getRegularHours());
        entity.setOvertimeHours(dto.getOvertimeHours() != null ? dto.getOvertimeHours() : java.math.BigDecimal.ZERO);
        entity.setHolidayHours(dto.getHolidayHours() != null ? dto.getHolidayHours() : java.math.BigDecimal.ZERO);
        entity.setSickHours(dto.getSickHours() != null ? dto.getSickHours() : java.math.BigDecimal.ZERO);
        entity.setVacationHours(dto.getVacationHours() != null ? dto.getVacationHours() : java.math.BigDecimal.ZERO);
        entity.setStatus(TimecardStatus.RECEIVED);
        entity.setApprovedBy(dto.getApprovedBy());
        timecardRepository.save(entity);
        return ResponseEntity.ok(toDto(entity));
    }

    /**
     * Reset a timecard's status back to RECEIVED so it can be re-processed.
     * PUT /api/payroll/timecards/{employeeId}/{payPeriodEndDate}/reset
     */
    @PutMapping("/{employeeId}/{payPeriodEndDate}/reset")
    public ResponseEntity<TimecardDto> resetTimecardStatus(
            @PathVariable String employeeId,
            @PathVariable String payPeriodEndDate) {
        LocalDate period = LocalDate.parse(payPeriodEndDate);
        TimecardId id = new TimecardId(employeeId, period);
        return timecardRepository.findById(id)
                .map(tc -> {
                    tc.setStatus(TimecardStatus.RECEIVED);
                    timecardRepository.save(tc);
                    return ResponseEntity.ok(toDto(tc));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private TimecardDto toDto(TimecardEntity e) {
        TimecardDto dto = new TimecardDto();
        dto.setEmployeeId(e.getEmployeeId());
        dto.setPayPeriodEndDate(e.getPayPeriodEndDate());
        dto.setRegularHours(e.getRegularHours());
        dto.setOvertimeHours(e.getOvertimeHours());
        dto.setHolidayHours(e.getHolidayHours());
        dto.setSickHours(e.getSickHours());
        dto.setVacationHours(e.getVacationHours());
        dto.setStatus(e.getStatus().name());
        dto.setApprovedBy(e.getApprovedBy());
        // Enrich with employee name
        employeeRepository.findById(e.getEmployeeId())
                .ifPresent(emp -> dto.setEmployeeName(emp.getEmployeeName()));
        return dto;
    }
}
