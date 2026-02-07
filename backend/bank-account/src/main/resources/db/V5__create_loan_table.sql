-- 贷款表
CREATE TABLE t_loan (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    loan_no VARCHAR(32) NOT NULL,
    product_type SMALLINT NOT NULL DEFAULT 1 COMMENT '1信用贷 2房贷 3车贷',
    amount DECIMAL(18,2) NOT NULL,
    rate DECIMAL(6,4) NOT NULL,
    term INT NOT NULL COMMENT '期限(月)',
    repayment_method SMALLINT NOT NULL DEFAULT 1 COMMENT '1等额本息 2等额本金 3先息后本',
    status SMALLINT NOT NULL DEFAULT 1 COMMENT '1审核中 2放款 3结清 4拒绝',
    apply_date DATE NOT NULL,
    approve_date DATE,
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_loan_user_id ON t_loan(user_id);
CREATE UNIQUE INDEX idx_loan_no ON t_loan(loan_no);

-- 还款计划表
CREATE TABLE t_repayment_plan (
    id BIGINT PRIMARY KEY,
    loan_id BIGINT NOT NULL,
    period INT NOT NULL COMMENT '期数',
    principal DECIMAL(18,2) NOT NULL COMMENT '本金',
    interest DECIMAL(18,2) NOT NULL COMMENT '利息',
    total_amount DECIMAL(18,2) NOT NULL COMMENT '本期应还',
    remaining_principal DECIMAL(18,2) NOT NULL COMMENT '剩余本金',
    due_date DATE NOT NULL COMMENT '应还日期',
    paid_date DATE COMMENT '实还日期',
    status SMALLINT NOT NULL DEFAULT 1 COMMENT '1待还 2已还 3逾期',
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_repayment_loan_id ON t_repayment_plan(loan_id);
CREATE INDEX idx_repayment_due_date ON t_repayment_plan(due_date);
