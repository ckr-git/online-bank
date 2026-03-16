CREATE TABLE t_workflow_action (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL,
    instance_id BIGINT NOT NULL,
    operator_id BIGINT NOT NULL,
    action_type VARCHAR(20) NOT NULL,
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wf_action_instance FOREIGN KEY (instance_id) REFERENCES t_workflow_instance(id)
);

COMMENT ON TABLE t_workflow_action IS '流程操作记录表(追加写入,不可修改)';
COMMENT ON COLUMN t_workflow_action.action_type IS 'APPROVE/REJECT/RETURN/CANCEL';

CREATE INDEX idx_wf_action_task ON t_workflow_action(task_id);
CREATE INDEX idx_wf_action_instance ON t_workflow_action(instance_id);
CREATE INDEX idx_wf_action_operator ON t_workflow_action(operator_id);
CREATE INDEX idx_wf_action_operator_task ON t_workflow_action(operator_id, task_id, created_at DESC);
