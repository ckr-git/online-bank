-- 理财产品表
CREATE TABLE t_finance_product (
    id BIGINT PRIMARY KEY,
    product_code VARCHAR(32) NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    risk_level SMALLINT NOT NULL,
    product_type SMALLINT NOT NULL,
    min_amount DECIMAL(18,2) NOT NULL DEFAULT 1000,
    expected_rate_min DECIMAL(6,4) NOT NULL,
    expected_rate_max DECIMAL(6,4) NOT NULL,
    term INT,
    status SMALLINT NOT NULL DEFAULT 1,
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_finance_product_code ON t_finance_product(product_code);

COMMENT ON TABLE t_finance_product IS '理财产品表';
COMMENT ON COLUMN t_finance_product.risk_level IS '1-R1低 2-R2中低 3-R3中 4-R4中高';
COMMENT ON COLUMN t_finance_product.product_type IS '1货币 2债券 3混合 4股票';
COMMENT ON COLUMN t_finance_product.min_amount IS '起购金额';
COMMENT ON COLUMN t_finance_product.term IS '期限(天), NULL为活期';
COMMENT ON COLUMN t_finance_product.status IS '1在售 2停售';

-- 用户持仓表
CREATE TABLE t_finance_holding (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    shares DECIMAL(18,4) NOT NULL,
    buy_date DATE NOT NULL,
    status SMALLINT NOT NULL DEFAULT 1,
    deleted SMALLINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_holding_user_id ON t_finance_holding(user_id);
CREATE INDEX idx_holding_product_id ON t_finance_holding(product_id);

COMMENT ON TABLE t_finance_holding IS '用户持仓表';
COMMENT ON COLUMN t_finance_holding.amount IS '持有金额';
COMMENT ON COLUMN t_finance_holding.shares IS '持有份额';
COMMENT ON COLUMN t_finance_holding.status IS '1持有 2已赎回';
