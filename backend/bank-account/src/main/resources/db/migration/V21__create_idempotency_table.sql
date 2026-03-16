-- 幂等记录表
CREATE TABLE t_idempotency_record (
    id BIGSERIAL PRIMARY KEY,
    request_id VARCHAR(64) NOT NULL,
    biz_type VARCHAR(32) NOT NULL,
    user_id BIGINT,
    result TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expire_at TIMESTAMP NOT NULL
);

CREATE UNIQUE INDEX idx_idempotency_request_biz ON t_idempotency_record(request_id, biz_type);
CREATE INDEX idx_idempotency_expire ON t_idempotency_record(expire_at);

COMMENT ON TABLE t_idempotency_record IS '幂等记录表';
COMMENT ON COLUMN t_idempotency_record.request_id IS '请求唯一标识';
COMMENT ON COLUMN t_idempotency_record.biz_type IS '业务类型';
COMMENT ON COLUMN t_idempotency_record.result IS '处理结果(JSON)';
COMMENT ON COLUMN t_idempotency_record.expire_at IS '过期时间';
