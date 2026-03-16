CREATE TABLE t_workflow_instance (
    id BIGINT PRIMARY KEY,
    definition_id BIGINT NOT NULL,
    biz_type VARCHAR(50) NOT NULL,
    biz_id VARCHAR(100) NOT NULL,
    current_state VARCHAR(50) NOT NULL,
    initiator_id BIGINT NOT NULL,
    status SMALLINT DEFAULT 1,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE t_workflow_instance IS '流程实例表';
COMMENT ON COLUMN t_workflow_instance.status IS '1=进行中, 2=已完成, 3=已取消';

CREATE INDEX idx_wf_inst_biz ON t_workflow_instance(biz_type, biz_id);
CREATE INDEX idx_wf_inst_initiator ON t_workflow_instance(initiator_id);
CREATE INDEX idx_wf_inst_definition ON t_workflow_instance(definition_id);
CREATE INDEX idx_wf_inst_status ON t_workflow_instance(status);
