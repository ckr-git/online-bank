-- 发件箱事件表(Outbox Pattern)
CREATE TABLE t_outbox_event (
    id BIGSERIAL PRIMARY KEY,
    aggregate_type VARCHAR(64) NOT NULL,
    aggregate_id VARCHAR(64) NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    payload TEXT NOT NULL,
    status SMALLINT NOT NULL DEFAULT 0,
    retry_count INT NOT NULL DEFAULT 0,
    max_retry INT NOT NULL DEFAULT 16,
    next_retry_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    error_message VARCHAR(512),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at TIMESTAMP
);

CREATE INDEX idx_outbox_dispatch ON t_outbox_event(status, next_retry_at, created_at);
CREATE INDEX idx_outbox_aggregate ON t_outbox_event(aggregate_type, aggregate_id);

COMMENT ON TABLE t_outbox_event IS '事件发件箱表';
COMMENT ON COLUMN t_outbox_event.aggregate_type IS '聚合根类型(ACCOUNT/LOAN/CARD等)';
COMMENT ON COLUMN t_outbox_event.aggregate_id IS '聚合根ID';
COMMENT ON COLUMN t_outbox_event.event_type IS '事件类型';
COMMENT ON COLUMN t_outbox_event.payload IS '事件负载(JSON)';
COMMENT ON COLUMN t_outbox_event.status IS '0待发送 1已发送 2发送失败';
COMMENT ON COLUMN t_outbox_event.retry_count IS '当前重试次数';
COMMENT ON COLUMN t_outbox_event.next_retry_at IS '下次重试时间';
