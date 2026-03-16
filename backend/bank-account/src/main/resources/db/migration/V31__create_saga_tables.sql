CREATE TABLE IF NOT EXISTS t_saga_instance (
    id BIGSERIAL PRIMARY KEY,
    saga_type VARCHAR(64) NOT NULL,
    biz_id VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    current_step INT NOT NULL DEFAULT 0,
    total_steps INT NOT NULL,
    payload JSONB NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_saga_instance IS 'Saga实例表';

CREATE INDEX IF NOT EXISTS idx_saga_instance_type_biz ON t_saga_instance(saga_type, biz_id);
CREATE INDEX IF NOT EXISTS idx_saga_instance_status ON t_saga_instance(status);

CREATE TABLE IF NOT EXISTS t_saga_step (
    id BIGSERIAL PRIMARY KEY,
    saga_instance_id BIGINT NOT NULL REFERENCES t_saga_instance(id),
    step_order INT NOT NULL,
    step_name VARCHAR(100) NOT NULL,
    status VARCHAR(32) NOT NULL,
    request_payload JSONB,
    response_payload JSONB,
    compensate_payload JSONB,
    error_message VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

COMMENT ON TABLE t_saga_step IS 'Saga步骤表';

CREATE UNIQUE INDEX IF NOT EXISTS idx_saga_step_instance_order ON t_saga_step(saga_instance_id, step_order);
CREATE INDEX IF NOT EXISTS idx_saga_step_status ON t_saga_step(status);
