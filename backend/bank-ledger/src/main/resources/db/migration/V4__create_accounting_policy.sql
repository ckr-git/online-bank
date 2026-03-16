CREATE TABLE IF NOT EXISTS t_accounting_policy (
    id BIGINT PRIMARY KEY,
    biz_type VARCHAR(50) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    debit_account_code VARCHAR(50) NOT NULL,
    credit_account_code VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_accounting_policy IS '记账策略表';

CREATE UNIQUE INDEX IF NOT EXISTS idx_policy_biz_event ON t_accounting_policy(biz_type, event_type) WHERE deleted = 0;
