-- V2__create_indexes.sql
-- Performance indexes on FK fields and frequently queried columns.
-- Source: DOC-02 Section 3  Relationship Map

-- -----------------------------------------------------------------------------
-- Payroll domain indexes
-- -----------------------------------------------------------------------------

-- TMCARD: Status + pay period filter (BR-088/089  PAYVAL processing)
CREATE INDEX idx_tmcard_period_stat ON payroll.tmcard (tmperd, tmstat);

-- TMCARD: Approver lookup (self-referencing via supervisor  BR-096)
CREATE INDEX idx_tmcard_aprv ON payroll.tmcard (tmaprv);

-- DEDMST: Employee-based lookup (ALG-008/015)
CREATE INDEX idx_dedmst_emp ON payroll.dedmst (ddemid, ddactv);

-- PAYHDR: Status + pay period filter (BR-131, BR-158  PAYTAX/PAYRPT processing)
CREATE INDEX idx_payhdr_period_stat ON payroll.payhdr (phperd, phstat);

-- PAYHDR: Department ordering for PAYRPT break logic (HV-075)
CREATE INDEX idx_payhdr_dept_period ON payroll.payhdr (phperd, phdept, phemid);

-- PAYERR: Employee + date for operator review
CREATE INDEX idx_payerr_emp_date ON payroll.payerr (eremid, erdate);

-- PAYERR: Error code + date for batch error reporting
CREATE INDEX idx_payerr_code_date ON payroll.payerr (ercode, erdate);

-- TAXMST: Bracket lookup (BR-138/144  DT-022)
CREATE INDEX idx_taxmst_lookup ON payroll.taxmst (txtype, txstat, txlobr);
