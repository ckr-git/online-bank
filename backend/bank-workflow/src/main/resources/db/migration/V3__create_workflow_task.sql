CREATE TABLE t_workflow_task (
    id BIGINT PRIMARY KEY,
    instance_id BIGINT NOT NULL,
    task_name VARCHAR(100) NOT NULL,
    assignee_role VARCHAR(50),
    assignee_id BIGINT,
    status SMALLINT DEFAULT 0,
    due_at TIMESTAMP,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wf_task_instance FOREIGN KEY (instance_id) REFERENCES t_workflow_instance(id)
);

COMMENT ON TABLE t_workflow_task IS '流程任务表';
COMMENT ON COLUMN t_workflow_task.status IS '0=待处理, 1=已通过, 2=已拒绝, 3=已取消';

CREATE INDEX idx_wf_task_instance ON t_workflow_task(instance_id);
CREATE INDEX idx_wf_task_role_status ON t_workflow_task(assignee_role, status);
CREATE INDEX idx_wf_task_assignee_status ON t_workflow_task(assignee_id, status);
