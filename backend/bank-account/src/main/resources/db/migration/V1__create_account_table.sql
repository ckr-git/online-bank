-- 账户表
CREATE TABLE t_account (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_no VARCHAR(19) NOT NULL,
    account_type SMALLINT DEFAULT 1,
    balance DECIMAL(18,2) DEFAULT 0,
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_account_user_id ON t_account(user_id);
CREATE UNIQUE INDEX idx_account_no ON t_account(account_no);

COMMENT ON TABLE t_account IS '账户表';
COMMENT ON COLUMN t_account.account_type IS '1活期 2定期';
COMMENT ON COLUMN t_account.status IS '1正常 2冻结';
