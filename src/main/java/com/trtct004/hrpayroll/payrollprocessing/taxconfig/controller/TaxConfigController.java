package com.trtct004.hrpayroll.payrollprocessing.taxconfig.controller;

import com.trtct004.hrpayroll.payrollprocessing.taxconfig.entity.TaxConfigEntity;
import com.trtct004.hrpayroll.payrollprocessing.taxconfig.service.TaxConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * FR-P03: REST controller for managing tax configuration entries.
 * Provides CRUD operations for the payroll.tax_config table.
 *
 * Read operations are available to all authenticated users.
 * Write operations (POST, PUT) require ADMIN role.
 */
@RestController
@RequestMapping("/api/payroll/tax-config")
@CrossOrigin(origins = "*")
@Tag(name = "Tax Configuration", description = "Manage tax configuration values with effective-date versioning")
public class TaxConfigController {

    private final TaxConfigService taxConfigService;

    public TaxConfigController(TaxConfigService taxConfigService) {
        this.taxConfigService = taxConfigService;
    }

    /**
     * List all active tax configuration entries.
     * Defaults to today's date if no asOfDate query parameter is provided.
     *
     * @param asOfDate optional effective date (defaults to today)
     * @return list of active TaxConfigEntity entries
     */
    @GetMapping
    @Operation(summary = "List all active tax configurations",
               description = "Returns all tax configuration entries that are active as of the specified date (defaults to today)")
    public ResponseEntity<List<TaxConfigEntity>> listActiveConfigs(
            @RequestParam(required = false) LocalDate asOfDate) {
        LocalDate effectiveDate = (asOfDate != null) ? asOfDate : LocalDate.now();
        List<TaxConfigEntity> configs = taxConfigService.getAllActiveConfigs(effectiveDate);
        return ResponseEntity.ok(configs);
    }

    /**
     * Get the version history for a specific configuration key.
     *
     * @param key the configuration key (e.g., "SS_RATE")
     * @return all versions of the configuration, most recent first
     */
    @GetMapping("/{key}/history")
    @Operation(summary = "Get configuration version history",
               description = "Returns all versions of a tax configuration key, ordered by effective date descending")
    public ResponseEntity<List<TaxConfigEntity>> getConfigHistory(@PathVariable String key) {
        List<TaxConfigEntity> history = taxConfigService.getConfigHistory(key);
        return ResponseEntity.ok(history);
    }

    /**
     * Create a new tax configuration entry.
     * Requires ADMIN role.
     *
     * @param entity the TaxConfigEntity to create
     * @return the created entity with generated ID
     */
    @PostMapping

    @Operation(summary = "Create a new tax configuration entry",
               description = "Creates a new tax configuration entry. Requires ADMIN role.")
    public ResponseEntity<TaxConfigEntity> createConfig(@RequestBody TaxConfigEntity entity) {
        TaxConfigEntity created = taxConfigService.createConfig(entity);
        return ResponseEntity.ok(created);
    }

    /**
     * Update an existing tax configuration entry.
     * Requires ADMIN role.
     *
     * @param id      the ID of the configuration entry to update
     * @param updates the updated field values
     * @return the updated entity
     */
    @PutMapping("/{id}")

    @Operation(summary = "Update a tax configuration entry",
               description = "Updates an existing tax configuration entry by ID. Requires ADMIN role.")
    public ResponseEntity<TaxConfigEntity> updateConfig(
            @PathVariable Long id,
            @RequestBody TaxConfigEntity updates) {
        TaxConfigEntity updated = taxConfigService.updateConfig(id, updates);
        return ResponseEntity.ok(updated);
    }
}
