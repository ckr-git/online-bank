CREATE TABLE IF NOT EXISTS t_reconciliation_task (
    id BIGSERIAL PRIMARY KEY,
    recon_type VARCHAR(30) NOT NULL,
    biz_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_count INT DEFAULT 0,
    match_count INT DEFAULT 0,
    diff_count INT DEFAULT 0,
    started_at TIMESTAMP,
    finished_at TIMESTAMP,
    error_msg TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_reconciliation_task IS '对账任务表';
COMMENT ON COLUMN t_reconciliation_task.recon_type IS 'INTERNAL/PRODUCT';
COMMENT ON COLUMN t_reconciliation_task.status IS 'PENDING/RUNNING/COMPLETED/FAILED';

CREATE INDEX IF NOT EXISTS idx_recon_task_date ON t_reconciliation_task(biz_date);
CREATE INDEX IF NOT EXISTS idx_recon_task_status ON t_reconciliation_task(status);
