CREATE TABLE IF NOT EXISTS t_export_file (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    report_type VARCHAR(64) NOT NULL,
    format VARCHAR(20) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size BIGINT DEFAULT 0,
    expire_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_export_file IS '导出文件表';

CREATE INDEX IF NOT EXISTS idx_export_file_user_id ON t_export_file(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_export_file_expire_at ON t_export_file(expire_at);
