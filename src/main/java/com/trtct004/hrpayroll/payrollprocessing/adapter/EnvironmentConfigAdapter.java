package com.trtct004.hrpayroll.payrollprocessing.adapter;

import com.trtct004.hrpayroll.payrollprocessing.util.PayrollConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * TRC-090, TRC-102, TRC-108: Environment Config Adapter — EXT-010
 * Loads environment configuration and manages payroll processing environment.
 * Maps to legacy PAYCL library override mechanism (BR-073–078, BR-087).
 * DT-009: Run mode library selection.
 */
@Component
public class EnvironmentConfigAdapter {

    @Value("${payroll.run.mode:P}")
    private String defaultRunMode;

    @Value("${payroll.library.test:PAYTEST}")
    private String testLibrary;

    @Value("${payroll.library.prod:PAYPROD}")
    private String prodLibrary;

    /**
     * EXT-010: Load environment configuration for a payroll run.
     * BR-071/072: Determine library based on run mode.
     * DT-009: Test mode → PAYTEST; Production → PAYPROD.
     *
     * @param runMode 'T' for test, any other value for production
     * @return EnvironmentConfig with library name and run mode
     */
    public EnvironmentConfig loadEnvironmentConfig(String runMode) {
        String resolvedRunMode = (runMode != null) ? runMode : defaultRunMode;
        String library;

        if (PayrollConstants.RUN_MODE_TEST.equals(resolvedRunMode)) {
            // BR-071: Test Mode Library Routing (HV-029, HV-030)
            library = testLibrary;
        } else {
            // BR-072: Production Mode Library Routing (HV-031)
            library = prodLibrary;
        }

        return new EnvironmentConfig(resolvedRunMode, library, testLibrary, prodLibrary);
    }

    /**
     * STEP-001 / BR-073–078: Execute environment setup — apply file routing.
     * In modernized Spring system: configure datasource routing or Spring profiles.
     */
    public void executeEnvironmentSetup(String library) {
        // In modernized system: datasource routing is handled by Spring profile/multi-tenant configuration
        // This method provides the hook for environment-specific setup equivalent to OVRDBF commands
    }

    /**
     * STEP-007 / BR-087: Execute environment cleanup — remove file overrides.
     * In modernized Spring system: release any resources acquired during setup.
     */
    public void executeEnvironmentCleanup(String library) {
        // In modernized system: cleanup is handled by Spring transaction/batch step lifecycle
        // This method provides the hook equivalent to DLTOVR commands for 6 payroll files
    }

    /**
     * Environment configuration record.
     */
    public record EnvironmentConfig(
            String runMode,
            String selectedLibrary,
            String testLibrary,
            String prodLibrary) {

        public boolean isTestMode() {
            return PayrollConstants.RUN_MODE_TEST.equals(runMode);
        }
    }
}
