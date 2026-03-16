-- 信用卡表
CREATE TABLE t_credit_card (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    card_no VARCHAR(19) NOT NULL,
    card_type SMALLINT NOT NULL DEFAULT 1,
    credit_limit DECIMAL(18,2) NOT NULL,
    available_limit DECIMAL(18,2) NOT NULL,
    bill_day SMALLINT NOT NULL DEFAULT 1,
    due_day SMALLINT NOT NULL DEFAULT 20,
    status SMALLINT NOT NULL DEFAULT 1,
    apply_date DATE NOT NULL,
    approve_date DATE,
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_card_user_id ON t_credit_card(user_id);
CREATE UNIQUE INDEX idx_card_no ON t_credit_card(card_no);

COMMENT ON TABLE t_credit_card IS '信用卡表';
COMMENT ON COLUMN t_credit_card.card_type IS '1普卡 2金卡 3白金卡';
COMMENT ON COLUMN t_credit_card.status IS '1审核中 2正常 3冻结 4注销';
COMMENT ON COLUMN t_credit_card.bill_day IS '账单日';
COMMENT ON COLUMN t_credit_card.due_day IS '还款日';

-- 信用卡账单表
CREATE TABLE t_credit_bill (
    id BIGINT PRIMARY KEY,
    card_id BIGINT NOT NULL,
    bill_month VARCHAR(7) NOT NULL,
    bill_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    min_payment DECIMAL(18,2) NOT NULL DEFAULT 0,
    paid_amount DECIMAL(18,2) NOT NULL DEFAULT 0,
    due_date DATE NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_bill_card_id ON t_credit_bill(card_id);
CREATE INDEX idx_bill_month ON t_credit_bill(bill_month);

COMMENT ON TABLE t_credit_bill IS '信用卡账单表';
COMMENT ON COLUMN t_credit_bill.bill_month IS '账单月份 yyyy-MM';
COMMENT ON COLUMN t_credit_bill.status IS '1未出账 2待还款 3已还清 4逾期';
