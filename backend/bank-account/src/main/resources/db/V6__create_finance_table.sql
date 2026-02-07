-- 理财产品表
CREATE TABLE t_finance_product (
    id BIGINT PRIMARY KEY,
    product_code VARCHAR(32) NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    risk_level SMALLINT NOT NULL COMMENT '1-R1低 2-R2中低 3-R3中 4-R4中高',
    product_type SMALLINT NOT NULL COMMENT '1货币 2债券 3混合 4股票',
    min_amount DECIMAL(18,2) NOT NULL DEFAULT 1000 COMMENT '起购金额',
    expected_rate_min DECIMAL(6,4) NOT NULL COMMENT '预期收益率下限',
    expected_rate_max DECIMAL(6,4) NOT NULL COMMENT '预期收益率上限',
    term INT COMMENT '期限(天)，NULL为活期',
    status SMALLINT NOT NULL DEFAULT 1 COMMENT '1在售 2停售',
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_finance_product_code ON t_finance_product(product_code);

-- 用户持仓表
CREATE TABLE t_finance_holding (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    amount DECIMAL(18,2) NOT NULL COMMENT '持有金额',
    shares DECIMAL(18,4) NOT NULL COMMENT '持有份额',
    buy_date DATE NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1 COMMENT '1持有 2已赎回',
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_holding_user_id ON t_finance_holding(user_id);
CREATE INDEX idx_holding_product_id ON t_finance_holding(product_id);
