-- 用户详情表
CREATE TABLE t_user_info (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    real_name VARCHAR(64) NOT NULL,
    id_card VARCHAR(64) NOT NULL,
    id_card_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_info_user_id ON t_user_info(user_id);
CREATE UNIQUE INDEX idx_user_info_id_card_hash ON t_user_info(id_card_hash);

COMMENT ON TABLE t_user_info IS '用户详情表';
COMMENT ON COLUMN t_user_info.real_name IS '真实姓名(加密)';
COMMENT ON COLUMN t_user_info.id_card IS '身份证号(加密)';
