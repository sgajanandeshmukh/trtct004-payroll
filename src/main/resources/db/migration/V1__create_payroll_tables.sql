-- V2__create_payroll_tables.sql
-- Creates all payroll domain tables: EMPMST, TMCARD, TAXMST, DEDMST, PAYHDR, PAYERR
-- Source: DOC-02 Data Architecture Report  DB-006 through DB-011
-- Note: All foreign key relationships are INFERRED (no explicit DDL constraints in legacy DDS system).
--       PII fields: EMPMST.EPNAME (NAME, HIGH), EMPMST.EPHDAT (IDENTIFIER, MEDIUM)

CREATE SCHEMA IF NOT EXISTS payroll;

-- -----------------------------------------------------------------------------
-- DB-006: Employee Master (EMPMST / EMPREC)
-- PII: epname (NAME, HIGH), ephdat (IDENTIFIER, MEDIUM)
-- Update pattern: YTD fields updated by PAYRPT each payroll cycle (ALG-016).
-- REG-018: YTD fields are W-2 source of record.
-- REG-019: YTD reset before first payroll of new calendar year.
-- -----------------------------------------------------------------------------

CREATE TABLE payroll.empmst (
    epemid  CHAR(6)         NOT NULL,                       -- FLD-DB006-001: Employee ID (PK)
    epname  VARCHAR(30)     NOT NULL,                       -- FLD-DB006-002: Employee Name [PII: NAME, HIGH]
    epdept  CHAR(4),                                        -- FLD-DB006-003: Department Code
    eptype  CHAR(1)         NOT NULL,                       -- FLD-DB006-004: Employment Type (F/P/C)
    epstat  CHAR(1)         NOT NULL DEFAULT 'A',           -- FLD-DB006-005: Employment Status (A/T)
    ephdat  DATE            NOT NULL,                       -- FLD-DB006-006: Hire Date [PII: IDENTIFIER, MEDIUM]
    eprate  NUMERIC(9,2)    NOT NULL,                       -- FLD-DB006-007: Hourly Rate [FINANCIAL]
    eppayf  CHAR(1)         NOT NULL,                       -- FLD-DB006-008: Pay Frequency (W/B)
    epfedx  CHAR(1)         NOT NULL,                       -- FLD-DB006-009: Federal Filing Status (S/M/H)
    epfexm  INTEGER         NOT NULL DEFAULT 0,             -- FLD-DB006-010: Federal Exemptions
    epstex  CHAR(1)         NOT NULL,                       -- FLD-DB006-011: State Filing Status (S/M/H)
    epsexm  INTEGER         NOT NULL DEFAULT 0,             -- FLD-DB006-012: State Exemptions
    epytdg  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB006-013: YTD Gross Pay [FINANCIAL, REG-018]
    epytdf  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB006-014: YTD Federal Tax [FINANCIAL, REG-018]
    epytds  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB006-015: YTD State Tax [FINANCIAL, REG-018]
    epytdi  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB006-016: YTD FICA [FINANCIAL, REG-018]
    epytdn  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB006-017: YTD Net Pay [FINANCIAL, REG-018]
    epytdd  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB006-018: YTD Deductions [FINANCIAL, REG-018]
    eplpdt  DATE,                                           -- FLD-DB006-019: Last Pay Date (BR-176)
    CONSTRAINT pk_empmst PRIMARY KEY (epemid),
    CONSTRAINT ck_empmst_type CHECK (eptype IN ('F', 'P', 'C')),
    CONSTRAINT ck_empmst_stat CHECK (epstat IN ('A', 'T')),
    CONSTRAINT ck_empmst_payf CHECK (eppayf IN ('W', 'B'))
);

COMMENT ON TABLE payroll.empmst IS 'DB-006: Employee Master  PII: epname (NAME,HIGH), ephdat (IDENTIFIER,MEDIUM). YTD fields are W-2 source of record (REG-018)';
COMMENT ON COLUMN payroll.empmst.epname IS '[PII: NAME, HIGH] Full legal employee name  restrict to authorized payroll users; mask in non-production';
COMMENT ON COLUMN payroll.empmst.ephdat IS '[PII: IDENTIFIER, MEDIUM] Hire date  HR-sensitive; restrict to authorized HR/payroll users';

-- -----------------------------------------------------------------------------
-- DB-007: Timecard Entry (TMCARD / TMREC)
-- Primary key: composite (tmemid + tmperd)  INFERRED
-- STM-002: status transitions RECEIVEDVALIDATED/INVALIDCALCULATEDPOSTED
-- -----------------------------------------------------------------------------

CREATE TABLE payroll.tmcard (
    tmemid  CHAR(6)         NOT NULL,                       -- FLD-DB007-001: Employee ID (PK part 1; FKempmst)
    tmperd  DATE            NOT NULL,                       -- FLD-DB007-002: Pay Period End Date (PK part 2)
    tmregh  NUMERIC(5,2)    NOT NULL DEFAULT 0,             -- FLD-DB007-003: Regular Hours (080, REG-001)
    tmovth  NUMERIC(5,2)    NOT NULL DEFAULT 0,             -- FLD-DB007-004: Overtime Hours (040, REG-002)
    tmhol   NUMERIC(5,2)    NOT NULL DEFAULT 0,             -- FLD-DB007-005: Holiday Hours
    tmsick  NUMERIC(5,2)    NOT NULL DEFAULT 0,             -- FLD-DB007-006: Sick Hours
    tmvac   NUMERIC(5,2)    NOT NULL DEFAULT 0,             -- FLD-DB007-007: Vacation Hours
    tmstat  VARCHAR(10)     NOT NULL DEFAULT 'RECEIVED',    -- FLD-DB007-008: Status (STM-002)
    tmaprv  CHAR(6)         NOT NULL,                       -- FLD-DB007-009: Approved By (FKempmst)
    CONSTRAINT pk_tmcard PRIMARY KEY (tmemid, tmperd),
    CONSTRAINT ck_tmcard_stat CHECK (tmstat IN ('RECEIVED', 'VALIDATED', 'INVALID', 'CALCULATED', 'POSTED')),
    CONSTRAINT ck_tmcard_regh CHECK (tmregh >= 0),
    CONSTRAINT ck_tmcard_ovth CHECK (tmovth >= 0)
);

COMMENT ON TABLE payroll.tmcard IS 'DB-007: Timecard Entry  STM-002 lifecycle; BR-088104 validation rules';

-- -----------------------------------------------------------------------------
-- DB-008: Tax Rate Table (TAXMST / TXREC)  Reference Data
-- Primary key: composite (txtype + txstat + txlobr)  INFERRED
-- REG-010 to REG-017: Requires annual SME review and update.
-- -----------------------------------------------------------------------------

CREATE TABLE payroll.taxmst (
    txtype  CHAR(1)         NOT NULL,                       -- FLD-DB008-001: Tax Type (F/S) (PK part 1)
    txstat  CHAR(1)         NOT NULL,                       -- FLD-DB008-002: Filing Status (S/M/H) (PK part 2)
    txlobr  NUMERIC(11,2)   NOT NULL,                       -- FLD-DB008-003: Low Bracket Amount (PK part 3) [FINANCIAL]
    txhibr  NUMERIC(11,2),                                  -- FLD-DB008-004: High Bracket Amount [FINANCIAL] (null = highest bracket)
    txrate  NUMERIC(5,4)    NOT NULL,                       -- FLD-DB008-005: Tax Rate (e.g., 0.2200)
    txbase  NUMERIC(9,2)    NOT NULL DEFAULT 0,             -- FLD-DB008-006: Base Tax Amount [FINANCIAL]
    txefdt  DATE,                                           -- FLD-DB008-007: Effective Date
    CONSTRAINT pk_taxmst PRIMARY KEY (txtype, txstat, txlobr),
    CONSTRAINT ck_taxmst_type CHECK (txtype IN ('F', 'S')),
    CONSTRAINT ck_taxmst_stat CHECK (txstat IN ('S', 'M', 'H'))
);

COMMENT ON TABLE payroll.taxmst IS 'DB-008: Tax Rate Table  REG-010 to REG-017: ALL values require annual SME + Legal + Finance review before first payroll run of each calendar year';

-- -----------------------------------------------------------------------------
-- DB-009: Deduction Master (DEDMST / DDREC)
-- Primary key: composite (ddemid + ddcode)  INFERRED
-- REG-020: Deduction YTD reset schedule may differ from payroll tax YTD reset.
-- -----------------------------------------------------------------------------

CREATE TABLE payroll.dedmst (
    ddemid  CHAR(6)         NOT NULL,                       -- FLD-DB009-001: Employee ID (PK part 1; FKempmst)
    ddcode  CHAR(4)         NOT NULL,                       -- FLD-DB009-002: Deduction Code (PK part 2)
    dddesc  VARCHAR(20),                                    -- FLD-DB009-003: Deduction Description
    ddtype  CHAR(1)         NOT NULL,                       -- FLD-DB009-004: Deduction Type (F=Flat, P=Percentage)
    ddamt   NUMERIC(9,2)    NOT NULL,                       -- FLD-DB009-005: Deduction Amount or Percent [FINANCIAL]
    ddmaxyr NUMERIC(11,2),                                  -- FLD-DB009-006: Annual Maximum [FINANCIAL] (null = no cap)
    ddytd   NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB009-007: YTD Deducted [FINANCIAL]
    ddactv  CHAR(1)         NOT NULL DEFAULT 'Y',           -- FLD-DB009-008: Active Indicator (Y/N)
    CONSTRAINT pk_dedmst PRIMARY KEY (ddemid, ddcode),
    CONSTRAINT ck_dedmst_type CHECK (ddtype IN ('F', 'P')),
    CONSTRAINT ck_dedmst_actv CHECK (ddactv IN ('Y', 'N'))
);

COMMENT ON TABLE payroll.dedmst IS 'DB-009: Deduction Master  REG-020: YTD reset schedule may differ from tax YTD reset';

-- -----------------------------------------------------------------------------
-- DB-010: Pay Header (PAYHDR / PHREC)
-- Primary key: composite (phemid + phperd)  INFERRED
-- STM-003: status lifecycle OPENCALCULATINGCALCULATEDPOSTINGPOSTEDCLOSED
-- -----------------------------------------------------------------------------

CREATE TABLE payroll.payhdr (
    phemid  CHAR(6)         NOT NULL,                       -- FLD-DB010-001: Employee ID (PK part 1; FKempmst)
    phperd  DATE            NOT NULL,                       -- FLD-DB010-002: Pay Period End Date (PK part 2)
    phname  VARCHAR(30),                                    -- FLD-DB010-003: Employee Name (denormalized)
    phdept  CHAR(4),                                        -- FLD-DB010-004: Department (denormalized)
    phregh  NUMERIC(5,2)    NOT NULL DEFAULT 0,             -- FLD-DB010-005: Regular Hours Paid
    phovth  NUMERIC(5,2)    NOT NULL DEFAULT 0,             -- FLD-DB010-006: Overtime Hours Paid
    phothh  NUMERIC(5,2)    NOT NULL DEFAULT 0,             -- FLD-DB010-007: Other Hours Paid
    phrate  NUMERIC(9,2)    NOT NULL,                       -- FLD-DB010-008: Pay Rate [FINANCIAL]
    phgrss  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB010-009: Gross Pay [FINANCIAL]
    phfedx  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB010-010: Federal Tax Withheld [FINANCIAL]
    phstax  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB010-011: State Tax Withheld [FINANCIAL]
    phfica  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB010-012: FICA Tax Withheld [FINANCIAL]
    phdedt  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB010-013: Total Deductions [FINANCIAL]
    phnetp  NUMERIC(11,2)   NOT NULL DEFAULT 0,             -- FLD-DB010-014: Net Pay [FINANCIAL]
    phpdat  DATE            NOT NULL,                       -- FLD-DB010-015: Pay Date
    phstat  VARCHAR(12)     NOT NULL DEFAULT 'OPEN',        -- FLD-DB010-016: Processing Status (STM-003)
    CONSTRAINT pk_payhdr PRIMARY KEY (phemid, phperd),
    CONSTRAINT ck_payhdr_stat CHECK (phstat IN ('OPEN', 'CALCULATING', 'CALCULATED', 'POSTING', 'POSTED', 'CLOSED'))
);

COMMENT ON TABLE payroll.payhdr IS 'DB-010: Pay Header  STM-003 lifecycle: PAYCALC creates/updates, PAYTAX updates taxes, PAYRPT marks POSTED; BR-129 tax fields initialized to 0';

-- -----------------------------------------------------------------------------
-- DB-011: Payroll Error Log (PAYERR / ERREC)
-- Note: Composite key (eremid + erdate) is non-unique in practice (SME-010).
--       Surrogate auto-increment erseq is the true primary key.
-- -----------------------------------------------------------------------------

CREATE TABLE payroll.payerr (
    erseq   BIGSERIAL       NOT NULL,                       -- Surrogate PK (SME-010: non-unique legacy composite key)
    eremid  CHAR(6)         NOT NULL,                       -- FLD-DB011-001: Employee ID (FKempmst)
    erpgm   VARCHAR(10)     NOT NULL,                       -- FLD-DB011-002: Program Name (PAYVAL/PAYCALC/PAYTAX/PAYRPT)
    ercode  CHAR(4)         NOT NULL,                       -- FLD-DB011-003: Error Code (E001-E009, C001, T001, P001)
    erdesc  VARCHAR(50),                                    -- FLD-DB011-004: Error Description
    erdate  DATE            NOT NULL,                       -- FLD-DB011-005: Error Date
    ertime  TIME,                                           -- FLD-DB011-006: Error Time
    CONSTRAINT pk_payerr PRIMARY KEY (erseq)
);

COMMENT ON TABLE payroll.payerr IS 'DB-011: Payroll Error Log  write-only sink; surrogate PK resolves SME-010 non-unique legacy key';
