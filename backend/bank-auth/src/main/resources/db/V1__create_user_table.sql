-- 用户表
CREATE TABLE t_user (
    id BIGINT PRIMARY KEY,
    phone VARCHAR(11) NOT NULL,
    password VARCHAR(128) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    status SMALLINT DEFAULT 1,
    login_fail_count INT DEFAULT 0,
    lock_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_user_phone ON t_user(phone);

COMMENT ON TABLE t_user IS '用户表';
COMMENT ON COLUMN t_user.status IS '1正常 2冻结';
