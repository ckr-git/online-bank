-- 交易表
CREATE TABLE t_transaction (
    id BIGINT PRIMARY KEY,
    tx_no VARCHAR(32) NOT NULL,
    from_account VARCHAR(19),
    to_account VARCHAR(19),
    amount DECIMAL(18,2) NOT NULL,
    tx_type SMALLINT NOT NULL,
    status SMALLINT DEFAULT 1,
    remark VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_tx_no ON t_transaction(tx_no);
CREATE INDEX idx_tx_from ON t_transaction(from_account);
CREATE INDEX idx_tx_to ON t_transaction(to_account);

COMMENT ON TABLE t_transaction IS '交易表';
COMMENT ON COLUMN t_transaction.tx_type IS '1转账 2存款 3取款';
COMMENT ON COLUMN t_transaction.status IS '1处理中 2成功 3失败';
