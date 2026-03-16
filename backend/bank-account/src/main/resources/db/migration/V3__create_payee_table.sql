-- 收款人表
CREATE TABLE t_payee (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    payee_name VARCHAR(50) NOT NULL,
    payee_account VARCHAR(19) NOT NULL,
    bank_name VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_payee_user_id ON t_payee(user_id);

COMMENT ON TABLE t_payee IS '收款人表';
