-- 定期存款表
CREATE TABLE t_deposit (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    term SMALLINT NOT NULL,
    rate DECIMAL(5,4) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_deposit_user_id ON t_deposit(user_id);
CREATE INDEX idx_deposit_account_id ON t_deposit(account_id);

COMMENT ON TABLE t_deposit IS '定期存款表';
COMMENT ON COLUMN t_deposit.term IS '期限：3/6/12/36月';
COMMENT ON COLUMN t_deposit.rate IS '年利率';
COMMENT ON COLUMN t_deposit.status IS '1持有中 2已到期 3已支取';
