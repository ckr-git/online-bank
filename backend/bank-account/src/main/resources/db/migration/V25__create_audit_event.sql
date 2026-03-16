CREATE TABLE t_audit_event (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    user_type VARCHAR(20),
    action VARCHAR(100) NOT NULL,
    resource_type VARCHAR(50),
    resource_id VARCHAR(100),
    detail TEXT,
    ip VARCHAR(50),
    device VARCHAR(255),
    request_id VARCHAR(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_audit_event IS '操作审计日志(追加写入,不可修改删除)';
COMMENT ON COLUMN t_audit_event.user_type IS 'CUSTOMER/ADMIN';
COMMENT ON COLUMN t_audit_event.action IS '操作类型(LOGIN/TRANSFER/LOAN_APPLY等)';
COMMENT ON COLUMN t_audit_event.detail IS '操作详情(JSON)';

CREATE INDEX idx_audit_user_time ON t_audit_event(user_id, created_at DESC);
CREATE INDEX idx_audit_action_time ON t_audit_event(action, created_at DESC);
CREATE INDEX idx_audit_resource ON t_audit_event(resource_type, resource_id);
CREATE INDEX idx_audit_request ON t_audit_event(request_id);
CREATE INDEX idx_audit_time ON t_audit_event(created_at DESC);
