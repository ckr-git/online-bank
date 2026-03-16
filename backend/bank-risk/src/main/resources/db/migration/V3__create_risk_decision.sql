CREATE TABLE IF NOT EXISTS t_risk_decision (
    id BIGSERIAL PRIMARY KEY,
    request_id VARCHAR(64) NOT NULL,
    user_id BIGINT,
    biz_type VARCHAR(50) NOT NULL,
    biz_id VARCHAR(64) NOT NULL,
    score NUMERIC(5,2) DEFAULT 0,
    decision VARCHAR(20) NOT NULL,
    matched_rules JSONB,
    feature_snapshot JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_risk_decision IS '风控决策记录表';

CREATE INDEX IF NOT EXISTS idx_decision_request ON t_risk_decision(request_id);
CREATE INDEX IF NOT EXISTS idx_decision_user ON t_risk_decision(user_id);
CREATE INDEX IF NOT EXISTS idx_decision_biz ON t_risk_decision(biz_type, biz_id);
CREATE INDEX IF NOT EXISTS idx_decision_created ON t_risk_decision(created_at DESC);
