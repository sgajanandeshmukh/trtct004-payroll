-- V7: FR-P04 — Payroll Calendar table for scheduling and duplicate prevention

CREATE TABLE IF NOT EXISTS payroll.payroll_calendar (
    id                BIGSERIAL    NOT NULL,
    pay_period_end    DATE         NOT NULL,
    pay_date          DATE         NOT NULL,
    run_mode          VARCHAR(1)   NOT NULL DEFAULT 'P',
    status            VARCHAR(20)  NOT NULL DEFAULT 'SCHEDULED',
    scheduled_by      VARCHAR(50)  NOT NULL,
    scheduled_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    executed_at       TIMESTAMP,
    result_status     VARCHAR(20),
    processed_count   INTEGER,
    error_count       INTEGER,
    notes             TEXT,
    CONSTRAINT pk_payroll_calendar PRIMARY KEY (id),
    CONSTRAINT ck_cal_status CHECK (status IN ('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'FAILED', 'CANCELLED')),
    CONSTRAINT uq_cal_period UNIQUE (pay_period_end, run_mode)
);

CREATE INDEX IF NOT EXISTS idx_cal_status ON payroll.payroll_calendar(status);
CREATE INDEX IF NOT EXISTS idx_cal_pay_date ON payroll.payroll_calendar(pay_date);
