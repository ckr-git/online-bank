ALTER TABLE t_account
ADD COLUMN IF NOT EXISTS currency VARCHAR(3) DEFAULT 'CNY',
ADD COLUMN IF NOT EXISTS available_balance NUMERIC(18,2) DEFAULT 0,
ADD COLUMN IF NOT EXISTS frozen_balance NUMERIC(18,2) DEFAULT 0,
ADD COLUMN IF NOT EXISTS account_category VARCHAR(20),
ADD COLUMN IF NOT EXISTS ledger_account_id BIGINT,
ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS branch_code VARCHAR(20);

COMMENT ON COLUMN t_account.currency IS '币种';
COMMENT ON COLUMN t_account.available_balance IS '可用余额';
COMMENT ON COLUMN t_account.frozen_balance IS '冻结金额';
COMMENT ON COLUMN t_account.account_category IS 'PERSONAL/CORPORATE';
COMMENT ON COLUMN t_account.version IS '乐观锁版本号';
COMMENT ON COLUMN t_account.branch_code IS '网点编码';

UPDATE t_account SET available_balance = balance WHERE available_balance = 0 AND balance > 0;
