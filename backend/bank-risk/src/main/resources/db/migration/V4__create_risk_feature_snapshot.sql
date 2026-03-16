CREATE TABLE IF NOT EXISTS t_risk_feature_snapshot (
    id BIGSERIAL PRIMARY KEY,
    decision_id BIGINT NOT NULL REFERENCES t_risk_decision(id),
    features JSONB NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_risk_feature_snapshot IS '风控特征快照表';

CREATE INDEX IF NOT EXISTS idx_feature_decision ON t_risk_feature_snapshot(decision_id);
