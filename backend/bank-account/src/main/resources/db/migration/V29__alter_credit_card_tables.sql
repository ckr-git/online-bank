-- Credit card enhancements
ALTER TABLE t_credit_card
ADD COLUMN IF NOT EXISTS workflow_instance_id BIGINT,
ADD COLUMN IF NOT EXISTS risk_decision_id BIGINT,
ADD COLUMN IF NOT EXISTS cash_limit NUMERIC(18,2),
ADD COLUMN IF NOT EXISTS billing_status SMALLINT DEFAULT 0;

COMMENT ON COLUMN t_credit_card.workflow_instance_id IS '审批流程实例ID';
COMMENT ON COLUMN t_credit_card.risk_decision_id IS '风控决策ID';
COMMENT ON COLUMN t_credit_card.cash_limit IS '取现额度';
COMMENT ON COLUMN t_credit_card.billing_status IS '0正常 1出账中';

CREATE INDEX IF NOT EXISTS idx_card_workflow ON t_credit_card(workflow_instance_id);

-- Credit bill enhancements
ALTER TABLE t_credit_bill
ADD COLUMN IF NOT EXISTS statement_date DATE,
ADD COLUMN IF NOT EXISTS close_date DATE,
ADD COLUMN IF NOT EXISTS interest_amount NUMERIC(18,2) DEFAULT 0,
ADD COLUMN IF NOT EXISTS fee_amount NUMERIC(18,2) DEFAULT 0,
ADD COLUMN IF NOT EXISTS late_fee NUMERIC(18,2) DEFAULT 0,
ADD COLUMN IF NOT EXISTS auto_debit_result SMALLINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS ledger_ref_no VARCHAR(64);

COMMENT ON COLUMN t_credit_bill.statement_date IS '出账日期';
COMMENT ON COLUMN t_credit_bill.close_date IS '截止日期';
COMMENT ON COLUMN t_credit_bill.interest_amount IS '利息金额';
COMMENT ON COLUMN t_credit_bill.fee_amount IS '手续费';
COMMENT ON COLUMN t_credit_bill.late_fee IS '滞纳金';
COMMENT ON COLUMN t_credit_bill.auto_debit_result IS '0未扣 1成功 2失败';
