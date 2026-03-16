CREATE TABLE t_admin_user_role (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES t_admin_user(id),
    role_id BIGINT NOT NULL REFERENCES t_admin_role(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_admin_user_role IS '管理员用户-角色关联表';

CREATE UNIQUE INDEX idx_admin_user_role ON t_admin_user_role(user_id, role_id);
CREATE INDEX idx_admin_user_role_role_id ON t_admin_user_role(role_id);

CREATE TABLE t_admin_role_permission (
    id BIGSERIAL PRIMARY KEY,
    role_id BIGINT NOT NULL REFERENCES t_admin_role(id),
    permission_id BIGINT NOT NULL REFERENCES t_admin_permission(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_admin_role_permission IS '管理员角色-权限关联表';

CREATE UNIQUE INDEX idx_admin_role_perm ON t_admin_role_permission(role_id, permission_id);
CREATE INDEX idx_admin_role_perm_permission_id ON t_admin_role_permission(permission_id);

-- ROLE_ADMIN gets all permissions
INSERT INTO t_admin_role_permission (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9);

-- ROLE_MANAGER gets workflow + customer
INSERT INTO t_admin_role_permission (role_id, permission_id) VALUES
(2, 1), (2, 2), (2, 3);

-- ROLE_RISK_OFFICER gets workflow + risk
INSERT INTO t_admin_role_permission (role_id, permission_id) VALUES
(3, 1), (3, 2), (3, 7);

-- Seed default admin user (password: Admin@123)
INSERT INTO t_admin_user (id, username, password, salt, real_name) VALUES
(1, 'admin', 'b4c2dbe185eca0932fd1f95322348406ccef2d6958347811144aae7b4eaf98b3', 'admin_salt_1', '系统管理员');

-- Assign ROLE_ADMIN to default admin
INSERT INTO t_admin_user_role (user_id, role_id) VALUES (1, 1);
