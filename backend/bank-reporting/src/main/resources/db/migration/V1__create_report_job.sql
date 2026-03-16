CREATE TABLE IF NOT EXISTS t_report_job (
    id BIGSERIAL PRIMARY KEY,
    report_type VARCHAR(64) NOT NULL,
    params JSONB,
    status VARCHAR(20) NOT NULL,
    file_path VARCHAR(500),
    error_message VARCHAR(1000),
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

COMMENT ON TABLE t_report_job IS '报表任务表';

CREATE INDEX IF NOT EXISTS idx_report_job_status ON t_report_job(status);
CREATE INDEX IF NOT EXISTS idx_report_job_created_by ON t_report_job(created_by);
CREATE INDEX IF NOT EXISTS idx_report_job_created_at ON t_report_job(created_at DESC);
