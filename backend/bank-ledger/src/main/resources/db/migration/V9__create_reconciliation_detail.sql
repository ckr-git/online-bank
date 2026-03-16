CREATE TABLE IF NOT EXISTS t_reconciliation_detail (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES t_reconciliation_task(id),
    account_id BIGINT NOT NULL,
    account_no VARCHAR(19),
    operational_balance NUMERIC(20,4) NOT NULL DEFAULT 0,
    ledger_balance NUMERIC(20,4) NOT NULL DEFAULT 0,
    diff_amount NUMERIC(20,4) NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'DIFF',
    resolution VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_reconciliation_detail IS '对账差异明细表';
COMMENT ON COLUMN t_reconciliation_detail.status IS 'MATCH/DIFF/UNRESOLVED';

CREATE INDEX IF NOT EXISTS idx_recon_detail_task ON t_reconciliation_detail(task_id);
CREATE INDEX IF NOT EXISTS idx_recon_detail_account ON t_reconciliation_detail(account_id);
