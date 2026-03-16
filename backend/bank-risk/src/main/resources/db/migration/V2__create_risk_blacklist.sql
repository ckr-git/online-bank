CREATE TABLE IF NOT EXISTS t_risk_blacklist (
    id BIGINT PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    value VARCHAR(255) NOT NULL,
    reason VARCHAR(500),
    expire_at TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_risk_blacklist IS '风控黑名单表';
COMMENT ON COLUMN t_risk_blacklist.type IS 'USER/IP/DEVICE/ACCOUNT';

CREATE UNIQUE INDEX IF NOT EXISTS idx_blacklist_type_value ON t_risk_blacklist(type, value) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_blacklist_expire ON t_risk_blacklist(expire_at);
