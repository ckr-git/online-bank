-- Finance product enhancements
ALTER TABLE t_finance_product
ADD COLUMN IF NOT EXISTS approval_status SMALLINT DEFAULT 1,
ADD COLUMN IF NOT EXISTS sale_start_at TIMESTAMP,
ADD COLUMN IF NOT EXISTS sale_end_at TIMESTAMP;

COMMENT ON COLUMN t_finance_product.approval_status IS '1待审 2通过 3拒绝';
COMMENT ON COLUMN t_finance_product.sale_start_at IS '开售时间';
COMMENT ON COLUMN t_finance_product.sale_end_at IS '停售时间';

-- Finance holding enhancements
ALTER TABLE t_finance_holding
ADD COLUMN IF NOT EXISTS settlement_status SMALLINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS nav_date DATE,
ADD COLUMN IF NOT EXISTS cost_basis NUMERIC(18,2),
ADD COLUMN IF NOT EXISTS ledger_ref_no VARCHAR(64);

COMMENT ON COLUMN t_finance_holding.settlement_status IS '0未结 1已结';
COMMENT ON COLUMN t_finance_holding.nav_date IS '净值日期';
COMMENT ON COLUMN t_finance_holding.cost_basis IS '成本基础';

-- Payee enhancements
ALTER TABLE t_payee
ADD COLUMN IF NOT EXISTS bank_code VARCHAR(20),
ADD COLUMN IF NOT EXISTS verified_status SMALLINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS verified_at TIMESTAMP;

COMMENT ON COLUMN t_payee.bank_code IS '银行编码';
COMMENT ON COLUMN t_payee.verified_status IS '0未验 1已验';
