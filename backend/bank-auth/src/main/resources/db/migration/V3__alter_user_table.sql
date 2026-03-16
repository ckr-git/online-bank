ALTER TABLE t_user
ADD COLUMN IF NOT EXISTS customer_no VARCHAR(20),
ADD COLUMN IF NOT EXISTS kyc_level SMALLINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS risk_level SMALLINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS last_login_at TIMESTAMP,
ADD COLUMN IF NOT EXISTS last_login_ip VARCHAR(45);

COMMENT ON COLUMN t_user.customer_no IS '客户编号';
COMMENT ON COLUMN t_user.kyc_level IS '0未认证 1基础 2增强';
COMMENT ON COLUMN t_user.risk_level IS '0低 1中 2高';
COMMENT ON COLUMN t_user.last_login_ip IS '最后登录IP';

CREATE UNIQUE INDEX IF NOT EXISTS idx_user_customer_no ON t_user(customer_no) WHERE customer_no IS NOT NULL;
