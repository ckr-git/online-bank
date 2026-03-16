CREATE TABLE IF NOT EXISTS t_gl_account (
    id BIGINT PRIMARY KEY,
    account_code VARCHAR(50) NOT NULL,
    account_name VARCHAR(200) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    parent_id BIGINT,
    level SMALLINT DEFAULT 1,
    currency VARCHAR(3) DEFAULT 'CNY',
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_gl_account IS '会计科目表';
COMMENT ON COLUMN t_gl_account.account_type IS 'ASSET/LIABILITY/INCOME/EXPENSE';

CREATE UNIQUE INDEX IF NOT EXISTS idx_gl_account_code ON t_gl_account(account_code);
CREATE INDEX IF NOT EXISTS idx_gl_account_parent ON t_gl_account(parent_id);
CREATE INDEX IF NOT EXISTS idx_gl_account_type ON t_gl_account(account_type);
