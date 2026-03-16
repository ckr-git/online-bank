INSERT INTO t_workflow_definition (id, name, biz_type, states, transitions, initial_state, version) VALUES
(1, 'LOAN_APPROVAL', 'LOAN',
 '["RISK_REVIEW", "MANAGER_REVIEW", "APPROVED", "REJECTED"]'::jsonb,
 '[
   {"fromState": "RISK_REVIEW", "action": "APPROVE", "toState": "MANAGER_REVIEW", "assigneeRole": "ROLE_MANAGER"},
   {"fromState": "RISK_REVIEW", "action": "REJECT", "toState": "REJECTED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "APPROVE", "toState": "APPROVED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "REJECT", "toState": "REJECTED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "RETURN", "toState": "RISK_REVIEW", "assigneeRole": "ROLE_RISK_OFFICER"}
 ]'::jsonb,
 'RISK_REVIEW', 1),

(2, 'CARD_APPROVAL', 'CREDIT_CARD',
 '["CREDIT_CHECK", "MANAGER_REVIEW", "APPROVED", "REJECTED"]'::jsonb,
 '[
   {"fromState": "CREDIT_CHECK", "action": "APPROVE", "toState": "MANAGER_REVIEW", "assigneeRole": "ROLE_MANAGER"},
   {"fromState": "CREDIT_CHECK", "action": "REJECT", "toState": "REJECTED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "APPROVE", "toState": "APPROVED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "REJECT", "toState": "REJECTED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "RETURN", "toState": "CREDIT_CHECK", "assigneeRole": "ROLE_RISK_OFFICER"}
 ]'::jsonb,
 'CREDIT_CHECK', 1),

(3, 'HIGH_VALUE_TRANSFER', 'TRANSFER',
 '["RISK_REVIEW", "MANAGER_REVIEW", "APPROVED", "REJECTED"]'::jsonb,
 '[
   {"fromState": "RISK_REVIEW", "action": "APPROVE", "toState": "MANAGER_REVIEW", "assigneeRole": "ROLE_MANAGER"},
   {"fromState": "RISK_REVIEW", "action": "REJECT", "toState": "REJECTED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "APPROVE", "toState": "APPROVED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "REJECT", "toState": "REJECTED", "assigneeRole": null},
   {"fromState": "MANAGER_REVIEW", "action": "RETURN", "toState": "RISK_REVIEW", "assigneeRole": "ROLE_RISK_OFFICER"}
 ]'::jsonb,
 'RISK_REVIEW', 1);
