-- 信用卡表
CREATE TABLE t_credit_card (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    card_no VARCHAR(19) NOT NULL,
    card_type SMALLINT NOT NULL DEFAULT 1 COMMENT '1普卡 2金卡 3白金卡',
    credit_limit DECIMAL(18,2) NOT NULL COMMENT '信用额度',
    available_limit DECIMAL(18,2) NOT NULL COMMENT '可用额度',
    bill_day SMALLINT NOT NULL DEFAULT 1 COMMENT '账单日',
    due_day SMALLINT NOT NULL DEFAULT 20 COMMENT '还款日',
    status SMALLINT NOT NULL DEFAULT 1 COMMENT '1审核中 2正常 3冻结 4注销',
    apply_date DATE NOT NULL,
    approve_date DATE,
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_card_user_id ON t_credit_card(user_id);
CREATE UNIQUE INDEX idx_card_no ON t_credit_card(card_no);

-- 信用卡账单表
CREATE TABLE t_credit_bill (
    id BIGINT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    bill_month VARCHAR(7) NOT NULL COMMENT '账单月份 yyyy-MM',
    bill_amount DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '账单金额',
    min_payment DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '最低还款额',
    paid_amount DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '已还金额',
    due_date DATE NOT NULL COMMENT '还款截止日',
    status SMALLINT NOT NULL DEFAULT 1 COMMENT '1未出账 2待还款 3已还清 4逾期',
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_bill_card_id ON t_credit_bill(card_id);
CREATE INDEX idx_bill_month ON t_credit_bill(bill_month);
