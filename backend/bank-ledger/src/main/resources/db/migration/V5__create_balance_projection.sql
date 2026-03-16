CREATE TABLE IF NOT EXISTS t_balance_projection (
    account_id BIGINT NOT NULL,
    gl_account_id BIGINT NOT NULL REFERENCES t_gl_account(id),
    available_balance NUMERIC(20,4) NOT NULL DEFAULT 0,
    frozen_balance NUMERIC(20,4) NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (account_id, gl_account_id)
);

COMMENT ON TABLE t_balance_projection IS '余额投影表';
