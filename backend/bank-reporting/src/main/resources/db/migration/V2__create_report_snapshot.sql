CREATE TABLE IF NOT EXISTS t_report_snapshot (
    id BIGSERIAL PRIMARY KEY,
    snapshot_type VARCHAR(50) NOT NULL,
    biz_date DATE NOT NULL,
    data JSONB NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_report_snapshot IS '报表快照表';

CREATE UNIQUE INDEX IF NOT EXISTS idx_report_snapshot_type_date ON t_report_snapshot(snapshot_type, biz_date);
