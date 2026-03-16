-- Deposit enhancements
ALTER TABLE t_deposit
ADD COLUMN IF NOT EXISTS maturity_status SMALLINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS interest_settlement_status SMALLINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS ledger_ref_no VARCHAR(64),
ADD COLUMN IF NOT EXISTS last_settlement_date DATE;

COMMENT ON COLUMN t_deposit.maturity_status IS '0未处理 1已结息 2已转存';
COMMENT ON COLUMN t_deposit.interest_settlement_status IS '0未结 1已结';
COMMENT ON COLUMN t_deposit.ledger_ref_no IS '关联记账凭证号';

-- Loan enhancements
ALTER TABLE t_loan
ADD COLUMN IF NOT EXISTS workflow_instance_id BIGINT,
ADD COLUMN IF NOT EXISTS risk_decision_id BIGINT,
ADD COLUMN IF NOT EXISTS approved_amount NUMERIC(18,2),
ADD COLUMN IF NOT EXISTS approved_rate NUMERIC(6,4),
ADD COLUMN IF NOT EXISTS disbursement_status SMALLINT DEFAULT 0,
ADD COLUMN IF NOT EXISTS ledger_ref_no VARCHAR(64),
ADD COLUMN IF NOT EXISTS overdue_status SMALLINT DEFAULT 0;

COMMENT ON COLUMN t_loan.workflow_instance_id IS '审批流程实例ID';
COMMENT ON COLUMN t_loan.risk_decision_id IS '风控决策ID';
COMMENT ON COLUMN t_loan.approved_amount IS '审批金额';
COMMENT ON COLUMN t_loan.approved_rate IS '审批利率';
COMMENT ON COLUMN t_loan.disbursement_status IS '0未放 1已放 2失败';
COMMENT ON COLUMN t_loan.overdue_status IS '0正常 1逾期';

CREATE INDEX IF NOT EXISTS idx_loan_workflow ON t_loan(workflow_instance_id);
CREATE INDEX IF NOT EXISTS idx_loan_risk_decision ON t_loan(risk_decision_id);

-- Repayment plan enhancements
ALTER TABLE t_repayment_plan
ADD COLUMN IF NOT EXISTS penalty_interest NUMERIC(18,2) DEFAULT 0,
ADD COLUMN IF NOT EXISTS overdue_days INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS ledger_ref_no VARCHAR(64),
ADD COLUMN IF NOT EXISTS batch_no VARCHAR(32),
ADD COLUMN IF NOT EXISTS auto_debit_status SMALLINT DEFAULT 0;

COMMENT ON COLUMN t_repayment_plan.penalty_interest IS '罚息金额';
COMMENT ON COLUMN t_repayment_plan.overdue_days IS '逾期天数';
COMMENT ON COLUMN t_repayment_plan.auto_debit_status IS '0未扣 1成功 2失败';
