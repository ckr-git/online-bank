CREATE TABLE t_admin_user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(128) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    real_name VARCHAR(50),
    status SMALLINT DEFAULT 1,
    last_login_at TIMESTAMP,
    login_fail_count INT DEFAULT 0,
    lock_time TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_admin_user IS '管理员用户表';
COMMENT ON COLUMN t_admin_user.status IS '状态: 1=正常, 2=冻结';

CREATE UNIQUE INDEX idx_admin_user_username ON t_admin_user(username);
