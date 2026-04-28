-- V3__add_constraints.sql
-- Foreign key constraints for payroll domain relationships.
-- IMPORTANT: All relationships below are INFERRED from field naming conventions,
-- data usage patterns in DDS source, and program behavior analysis.
-- No explicit FK constraints existed in the legacy RPG/DDS environment.
-- Source: DOC-02 Section 3  Data Relationship Map

-- -----------------------------------------------------------------------------
-- Payroll domain FK constraints (DOC-02 Section 3.3)
-- -----------------------------------------------------------------------------

-- INFERRED: TMCARD.tmemid  EMPMST.epemid (One-to-Many  employee has many timecards)
ALTER TABLE payroll.tmcard
    ADD CONSTRAINT fk_tmcard_emp
    FOREIGN KEY (tmemid) REFERENCES payroll.empmst (epemid);

-- INFERRED: TMCARD.tmaprv  EMPMST.epemid (Self-referencing  supervisor approves timecards)
ALTER TABLE payroll.tmcard
    ADD CONSTRAINT fk_tmcard_aprv
    FOREIGN KEY (tmaprv) REFERENCES payroll.empmst (epemid);

-- INFERRED: DEDMST.ddemid  EMPMST.epemid (One-to-Many  employee has deduction elections)
ALTER TABLE payroll.dedmst
    ADD CONSTRAINT fk_dedmst_emp
    FOREIGN KEY (ddemid) REFERENCES payroll.empmst (epemid);

-- INFERRED: PAYHDR.phemid  EMPMST.epemid (One-to-Many  employee has one Pay Header per period)
ALTER TABLE payroll.payhdr
    ADD CONSTRAINT fk_payhdr_emp
    FOREIGN KEY (phemid) REFERENCES payroll.empmst (epemid);

-- INFERRED: PAYERR.eremid  EMPMST.epemid (One-to-Many  employee may have many error log entries)
ALTER TABLE payroll.payerr
    ADD CONSTRAINT fk_payerr_emp
    FOREIGN KEY (eremid) REFERENCES payroll.empmst (epemid);
