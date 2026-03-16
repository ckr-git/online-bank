ALTER TABLE t_transaction
ADD COLUMN IF NOT EXISTS biz_type VARCHAR(50),
ADD COLUMN IF NOT EXISTS biz_id VARCHAR(64),
ADD COLUMN IF NOT EXISTS request_id VARCHAR(64),
ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(64),
ADD COLUMN IF NOT EXISTS channel VARCHAR(20),
ADD COLUMN IF NOT EXISTS risk_decision_id BIGINT,
ADD COLUMN IF NOT EXISTS workflow_instance_id BIGINT,
ADD COLUMN IF NOT EXISTS failure_reason VARCHAR(500);

COMMENT ON COLUMN t_transaction.biz_type IS '业务类型';
COMMENT ON COLUMN t_transaction.channel IS '渠道: WEB/APP/API';
COMMENT ON COLUMN t_transaction.failure_reason IS '失败原因';

CREATE INDEX IF NOT EXISTS idx_tx_request_id ON t_transaction(request_id);
CREATE INDEX IF NOT EXISTS idx_tx_biz ON t_transaction(biz_type, biz_id);
CREATE INDEX IF NOT EXISTS idx_tx_risk_decision ON t_transaction(risk_decision_id);
