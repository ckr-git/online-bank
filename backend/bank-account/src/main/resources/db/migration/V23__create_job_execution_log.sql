CREATE TABLE t_job_execution_log (
    id BIGSERIAL PRIMARY KEY,
    job_name VARCHAR(100) NOT NULL,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    status VARCHAR(20) DEFAULT 'RUNNING',
    processed_count INT DEFAULT 0,
    error_msg TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_job_execution_log IS '定时任务执行日志';
COMMENT ON COLUMN t_job_execution_log.status IS 'RUNNING/SUCCESS/FAILED';

CREATE INDEX idx_job_log_name_time ON t_job_execution_log(job_name, start_time DESC);
