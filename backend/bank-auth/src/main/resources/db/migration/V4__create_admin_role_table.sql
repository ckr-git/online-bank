CREATE TABLE t_admin_role (
    id BIGINT PRIMARY KEY,
    role_code VARCHAR(50) NOT NULL,
    role_name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_admin_role IS '管理员角色表';
COMMENT ON COLUMN t_admin_role.status IS '状态: 1=启用, 0=禁用';

CREATE UNIQUE INDEX idx_admin_role_code ON t_admin_role(role_code);

INSERT INTO t_admin_role (id, role_code, role_name, description) VALUES
(1, 'ROLE_ADMIN', '系统管理员', '系统管理员，拥有所有权限'),
(2, 'ROLE_MANAGER', '客户经理', '审批贷款、信用卡申请'),
(3, 'ROLE_RISK_OFFICER', '风控专员', '审批高风险交易');
