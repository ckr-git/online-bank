-- Add unique constraints and composite indexes for scheduled jobs

-- Prevent duplicate credit bills for same card+month
CREATE UNIQUE INDEX IF NOT EXISTS idx_bill_card_month_unique ON t_credit_bill(card_id, bill_month) WHERE deleted = 0;

-- Prevent duplicate repayment plans for same loan+period
CREATE UNIQUE INDEX IF NOT EXISTS idx_plan_loan_period_unique ON t_repayment_plan(loan_id, period) WHERE deleted = 0;

-- Composite indexes for batch job queries
CREATE INDEX IF NOT EXISTS idx_plan_status_due_date ON t_repayment_plan(status, due_date, deleted);
CREATE INDEX IF NOT EXISTS idx_deposit_status_end_date ON t_deposit(status, end_date, deleted);
CREATE INDEX IF NOT EXISTS idx_card_status_bill_day ON t_credit_card(status, bill_day, deleted);
