CREATE TABLE t_notification_template (
    id BIGINT PRIMARY KEY,
    template_code VARCHAR(100) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    title_template VARCHAR(200),
    content_template TEXT NOT NULL,
    biz_type VARCHAR(50),
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_notification_template IS '通知模板表';
COMMENT ON COLUMN t_notification_template.channel IS 'SMS/IN_APP/EMAIL';

CREATE UNIQUE INDEX idx_notif_template_code ON t_notification_template(template_code);
