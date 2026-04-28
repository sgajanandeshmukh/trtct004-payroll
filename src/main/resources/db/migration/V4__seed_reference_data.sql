-- V4__seed_reference_data.sql
-- Seeds payroll reference data: tax brackets, employees, deductions.
-- NOTE: All employee and timecard data uses SYNTHETIC/NON-PII values only.
-- PII masking: Employee names are placeholder values for test environments only.

-- -----------------------------------------------------------------------------
-- Tax Rate Table  DB-008 (TAXMST)
-- REG-010 to REG-017: SME-REQUIRED  All values must be verified annually.
-- Values below are ILLUSTRATIVE ONLY and must NOT be used for production payroll
-- without SME, Legal, and Finance sign-off per REG-010 to REG-017.
-- -----------------------------------------------------------------------------

-- Federal Tax Brackets  Single (S)  ILLUSTRATIVE ONLY
INSERT INTO payroll.taxmst (txtype, txstat, txlobr, txhibr, txrate, txbase, txefdt) VALUES
    ('F', 'S',        0.00,    11600.00, 0.1000,    0.00, '2026-01-01'),
    ('F', 'S',    11600.00,    47150.00, 0.1200, 1160.00, '2026-01-01'),
    ('F', 'S',    47150.00,   100525.00, 0.2200, 5426.00, '2026-01-01'),
    ('F', 'S',   100525.00,   191950.00, 0.2400,17168.50, '2026-01-01'),
    ('F', 'S',   191950.00,   243725.00, 0.3200,39110.50, '2026-01-01'),
    ('F', 'S',   243725.00,   609350.00, 0.3500,55697.50, '2026-01-01'),
    ('F', 'S',   609350.00,         NULL, 0.3700,183647.25, '2026-01-01');

-- Federal Tax Brackets  Married (M)  ILLUSTRATIVE ONLY
INSERT INTO payroll.taxmst (txtype, txstat, txlobr, txhibr, txrate, txbase, txefdt) VALUES
    ('F', 'M',        0.00,    23200.00, 0.1000,    0.00, '2026-01-01'),
    ('F', 'M',    23200.00,    94300.00, 0.1200, 2320.00, '2026-01-01'),
    ('F', 'M',    94300.00,   201050.00, 0.2200,10852.00, '2026-01-01'),
    ('F', 'M',   201050.00,   383900.00, 0.2400,34337.00, '2026-01-01'),
    ('F', 'M',   383900.00,   487450.00, 0.3200,78221.00, '2026-01-01'),
    ('F', 'M',   487450.00,   731200.00, 0.3500,111357.00, '2026-01-01'),
    ('F', 'M',   731200.00,         NULL, 0.3700,196669.50, '2026-01-01');

-- State Tax Brackets  Single (S)  ILLUSTRATIVE ONLY (sample flat-rate state)
INSERT INTO payroll.taxmst (txtype, txstat, txlobr, txhibr, txrate, txbase, txefdt) VALUES
    ('S', 'S',        0.00,    10000.00, 0.0300,   0.00, '2026-01-01'),
    ('S', 'S',    10000.00,    50000.00, 0.0500, 300.00, '2026-01-01'),
    ('S', 'S',    50000.00,         NULL, 0.0700, 2300.00, '2026-01-01');

-- State Tax Brackets  Married (M)  ILLUSTRATIVE ONLY
INSERT INTO payroll.taxmst (txtype, txstat, txlobr, txhibr, txrate, txbase, txefdt) VALUES
    ('S', 'M',        0.00,    20000.00, 0.0300,   0.00, '2026-01-01'),
    ('S', 'M',    20000.00,   100000.00, 0.0500, 600.00, '2026-01-01'),
    ('S', 'M',   100000.00,         NULL, 0.0700, 4600.00, '2026-01-01');

-- -----------------------------------------------------------------------------
-- Synthetic Employee Seed Data (NON-PII  placeholder names for test only)
-- SYNTHETIC: Names are not real persons. Hire dates are fictional.
-- -----------------------------------------------------------------------------

INSERT INTO payroll.empmst
    (epemid, epname, epdept, eptype, epstat, ephdat, eprate, eppayf, epfedx, epfexm, epstex, epsexm)
VALUES
    ('E00001', 'Test Employee FT1', 'MFGD', 'F', 'A', '2020-01-15', 25.00, 'B', 'S', 1, 'S', 1),
    ('E00002', 'Test Employee FT2', 'WHSD', 'F', 'A', '2019-06-01', 22.50, 'B', 'M', 2, 'M', 2),
    ('E00003', 'Test Employee PT1', 'ADMN', 'P', 'A', '2021-03-10', 18.00, 'W', 'S', 0, 'S', 0),
    ('E00004', 'Test Employee CON', 'TECH', 'C', 'A', '2022-09-01', 75.00, 'B', 'S', 0, 'S', 0),
    ('E00005', 'Test Manager MGR',  'MFGD', 'F', 'A', '2015-01-01', 45.00, 'B', 'M', 3, 'M', 3);

-- Seed sample deduction elections
INSERT INTO payroll.dedmst (ddemid, ddcode, dddesc, ddtype, ddamt, ddmaxyr, ddytd, ddactv) VALUES
    ('E00001', '401K', '401K Contribution',    'P', 6.00,  22500.00, 0.00, 'Y'),
    ('E00001', 'HLTH', 'Health Insurance',     'F', 150.00, 1800.00, 0.00, 'Y'),
    ('E00002', '401K', '401K Contribution',    'P', 6.00,  22500.00, 0.00, 'Y'),
    ('E00003', 'HLTH', 'Health Insurance',     'F', 100.00, 1200.00, 0.00, 'Y');
