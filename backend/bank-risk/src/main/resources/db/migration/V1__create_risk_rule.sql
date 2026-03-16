CREATE TABLE IF NOT EXISTS t_risk_rule (
    id BIGINT PRIMARY KEY,
    rule_code VARCHAR(100) NOT NULL,
    rule_name VARCHAR(200) NOT NULL,
    rule_type VARCHAR(50) NOT NULL,
    biz_type VARCHAR(50) NOT NULL,
    condition_expr TEXT,
    threshold NUMERIC(18,2),
    action VARCHAR(20) NOT NULL,
    priority INT NOT NULL DEFAULT 0,
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_risk_rule IS '风控规则表';
COMMENT ON COLUMN t_risk_rule.rule_type IS 'HARD/THRESHOLD/FREQUENCY/GEO/DEVICE';
COMMENT ON COLUMN t_risk_rule.condition_expr IS '规则条件表达式(JSON)';
COMMENT ON COLUMN t_risk_rule.action IS 'PASS/BLOCK/REVIEW';

CREATE UNIQUE INDEX IF NOT EXISTS idx_risk_rule_code ON t_risk_rule(rule_code);
CREATE INDEX IF NOT EXISTS idx_risk_rule_biz_status ON t_risk_rule(biz_type, status);
CREATE INDEX IF NOT EXISTS idx_risk_rule_priority ON t_risk_rule(status, priority);
