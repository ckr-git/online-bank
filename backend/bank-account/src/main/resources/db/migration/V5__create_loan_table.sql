-- 贷款表
CREATE TABLE t_loan (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    loan_no VARCHAR(32) NOT NULL,
    product_type SMALLINT NOT NULL DEFAULT 1,
    amount DECIMAL(18,2) NOT NULL,
    rate DECIMAL(6,4) NOT NULL,
    term INT NOT NULL,
    repayment_method SMALLINT NOT NULL DEFAULT 1,
    status SMALLINT NOT NULL DEFAULT 1,
    apply_date DATE NOT NULL,
    approve_date DATE,
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_loan_user_id ON t_loan(user_id);
CREATE UNIQUE INDEX idx_loan_no ON t_loan(loan_no);

COMMENT ON TABLE t_loan IS '贷款表';
COMMENT ON COLUMN t_loan.product_type IS '1信用贷 2房贷 3车贷';
COMMENT ON COLUMN t_loan.term IS '期限(月)';
COMMENT ON COLUMN t_loan.repayment_method IS '1等额本息 2等额本金 3先息后本';
COMMENT ON COLUMN t_loan.status IS '1审核中 2放款 3结清 4拒绝';

-- 还款计划表
CREATE TABLE t_repayment_plan (
    id BIGINT PRIMARY KEY,
    loan_id BIGINT NOT NULL,
    period INT NOT NULL,
    principal DECIMAL(18,2) NOT NULL,
    interest DECIMAL(18,2) NOT NULL,
    total_amount DECIMAL(18,2) NOT NULL,
    remaining_principal DECIMAL(18,2) NOT NULL,
    due_date DATE NOT NULL,
    paid_date DATE,
    status SMALLINT NOT NULL DEFAULT 1,
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_repayment_loan_id ON t_repayment_plan(loan_id);
CREATE INDEX idx_repayment_due_date ON t_repayment_plan(due_date);

COMMENT ON TABLE t_repayment_plan IS '还款计划表';
COMMENT ON COLUMN t_repayment_plan.period IS '期数';
COMMENT ON COLUMN t_repayment_plan.status IS '1待还 2已还 3逾期';
