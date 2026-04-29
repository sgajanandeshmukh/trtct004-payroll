-- V6: FR-P03 — Tax Configuration table (replaces hardcoded PayrollConstants HV-058 to HV-065)

CREATE TABLE IF NOT EXISTS payroll.tax_config (
    id             BIGSERIAL    NOT NULL,
    config_key     VARCHAR(50)  NOT NULL,
    config_value   VARCHAR(100) NOT NULL,
    value_type     VARCHAR(20)  NOT NULL DEFAULT 'DECIMAL',
    effective_from DATE         NOT NULL,
    effective_to   DATE,
    description    VARCHAR(200),
    hv_id          VARCHAR(10),
    created_by     VARCHAR(50)  NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_tax_config PRIMARY KEY (id),
    CONSTRAINT uq_tax_config UNIQUE (config_key, effective_from)
);

CREATE INDEX IF NOT EXISTS idx_tax_config_key ON payroll.tax_config(config_key);
CREATE INDEX IF NOT EXISTS idx_tax_config_dates ON payroll.tax_config(effective_from, effective_to);

-- Seed with current PayrollConstants values
INSERT INTO payroll.tax_config (config_key, config_value, value_type, effective_from, description, hv_id, created_by) VALUES
    ('SS_RATE',                       '0.0620',     'DECIMAL', '2026-01-01', 'Social Security employee withholding rate (6.20%)',   'HV-058', 'SYSTEM'),
    ('SS_WAGE_BASE',                  '168600.00',  'DECIMAL', '2026-01-01', 'Social Security annual wage base',                    'HV-059', 'SYSTEM'),
    ('MEDICARE_BASE_RATE',            '0.0145',     'DECIMAL', '2026-01-01', 'Medicare base withholding rate (1.45%)',               'HV-060', 'SYSTEM'),
    ('MEDICARE_SURCHARGE_RATE',       '0.0090',     'DECIMAL', '2026-01-01', 'Additional Medicare surcharge rate (0.90%)',           'HV-061', 'SYSTEM'),
    ('MEDICARE_SURCHARGE_THRESHOLD',  '200000.00',  'DECIMAL', '2026-01-01', 'Medicare surcharge threshold ($200,000)',              'HV-062', 'SYSTEM'),
    ('EXEMPTION_ALLOWANCE_PER_CLAIM', '4300.00',    'DECIMAL', '2026-01-01', 'Federal/state exemption allowance per claim ($4,300)', 'HV-063', 'SYSTEM'),
    ('PAY_PERIODS_WEEKLY',            '52',         'INTEGER', '2026-01-01', 'Weekly pay periods per year',                         'HV-064', 'SYSTEM'),
    ('PAY_PERIODS_BIWEEKLY',          '26',         'INTEGER', '2026-01-01', 'Bi-weekly pay periods per year',                      'HV-065', 'SYSTEM');
