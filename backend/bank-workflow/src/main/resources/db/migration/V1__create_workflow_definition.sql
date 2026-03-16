CREATE TABLE t_workflow_definition (
    id BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    biz_type VARCHAR(50) NOT NULL,
    states JSONB NOT NULL,
    transitions JSONB NOT NULL,
    initial_state VARCHAR(50) NOT NULL,
    version INT DEFAULT 1,
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_workflow_definition IS '流程定义表';
COMMENT ON COLUMN t_workflow_definition.states IS '状态列表(JSON数组)';
COMMENT ON COLUMN t_workflow_definition.transitions IS '状态转换规则(JSON数组)';
COMMENT ON COLUMN t_workflow_definition.initial_state IS '初始状态';

CREATE UNIQUE INDEX idx_wf_def_name_version ON t_workflow_definition(name, version);
CREATE INDEX idx_wf_def_biz_type ON t_workflow_definition(biz_type);
