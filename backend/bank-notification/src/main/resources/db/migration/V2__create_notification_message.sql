CREATE TABLE t_notification_message (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    channel VARCHAR(20) NOT NULL,
    title VARCHAR(200),
    content TEXT NOT NULL,
    status SMALLINT DEFAULT 0,
    biz_type VARCHAR(50),
    biz_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP
);

COMMENT ON TABLE t_notification_message IS '通知消息表';
COMMENT ON COLUMN t_notification_message.status IS '0=未读, 1=已读';

CREATE INDEX idx_notif_msg_user_status ON t_notification_message(user_id, status, created_at DESC);
CREATE INDEX idx_notif_msg_biz ON t_notification_message(biz_type, biz_id);
