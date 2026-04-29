-- V5: FR-P06 (RBAC) app_user table + FR-P02 (Audit Trail) audit_log table

CREATE TABLE IF NOT EXISTS payroll.app_user (
    id           BIGSERIAL    NOT NULL,
    username     VARCHAR(50)  NOT NULL,
    password     VARCHAR(255) NOT NULL,
    role         VARCHAR(20)  NOT NULL DEFAULT 'PAYROLL_VIEWER',
    display_name VARCHAR(100),
    active       BOOLEAN      NOT NULL DEFAULT true,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_app_user PRIMARY KEY (id),
    CONSTRAINT uq_app_user_username UNIQUE (username),
    CONSTRAINT ck_app_user_role CHECK (role IN ('PAYROLL_ADMIN', 'PAYROLL_VIEWER'))
);

-- Seed default users (password = BCrypt hash of 'admin' and 'viewer')
INSERT INTO payroll.app_user (username, password, role, display_name) VALUES
    ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'PAYROLL_ADMIN', 'System Administrator'),
    ('viewer', '$2a$10$dXJ3SW6G7P50lGmMQgel2uGm6Helo1u1V.B8RSKPesWJf3LNkCkCS', 'PAYROLL_VIEWER', 'Read-Only User');

CREATE TABLE IF NOT EXISTS payroll.audit_log (
    id           BIGSERIAL    NOT NULL,
    entity_type  VARCHAR(50)  NOT NULL,
    entity_id    VARCHAR(100) NOT NULL,
    action       VARCHAR(20)  NOT NULL,
    field_name   VARCHAR(50),
    old_value    TEXT,
    new_value    TEXT,
    changed_by   VARCHAR(50)  NOT NULL,
    changed_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_audit_log PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_audit_entity ON payroll.audit_log(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_audit_changed_at ON payroll.audit_log(changed_at);
CREATE INDEX IF NOT EXISTS idx_audit_changed_by ON payroll.audit_log(changed_by);
