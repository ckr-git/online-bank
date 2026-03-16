INSERT INTO t_notification_template (id, template_code, channel, title_template, content_template, biz_type) VALUES
(1, 'LOAN_SUBMITTED', 'IN_APP', '贷款申请已提交', '您的贷款申请(编号: {{loanNo}})已提交，金额{{amount}}元，预计1-3个工作日审批完成。', 'LOAN'),
(2, 'LOAN_APPROVED', 'IN_APP', '贷款审批通过', '恭喜！您的贷款(编号: {{loanNo}})已审批通过，批准金额{{amount}}元，利率{{rate}}%。', 'LOAN'),
(3, 'LOAN_REJECTED', 'IN_APP', '贷款申请被拒绝', '很遗憾，您的贷款申请(编号: {{loanNo}})未通过审批。原因: {{reason}}', 'LOAN'),
(4, 'CARD_APPROVED', 'IN_APP', '信用卡申请通过', '恭喜！您的{{cardType}}信用卡已审批通过，信用额度{{creditLimit}}元。', 'CREDIT_CARD'),
(5, 'CARD_REJECTED', 'IN_APP', '信用卡申请被拒绝', '很遗憾，您的信用卡申请未通过审批。原因: {{reason}}', 'CREDIT_CARD'),
(6, 'TRANSFER_SUCCESS', 'IN_APP', '转账成功', '您向{{payeeName}}转账{{amount}}元已成功，交易编号: {{txNo}}。', 'TRANSFER'),
(7, 'DEPOSIT_MATURED', 'IN_APP', '定期存款到期', '您的定期存款已到期，本金{{principal}}元，利息{{interest}}元，合计{{total}}元已转入活期账户。', 'DEPOSIT'),
(8, 'BILL_GENERATED', 'IN_APP', '信用卡账单已出', '您{{billMonth}}月信用卡账单已出，账单金额{{billAmount}}元，最低还款{{minPayment}}元，还款日{{dueDate}}。', 'CREDIT_CARD'),
(9, 'REPAYMENT_DUE', 'IN_APP', '还款日提醒', '您的贷款(编号: {{loanNo}})第{{period}}期还款{{amount}}元，还款日为{{dueDate}}，请确保账户余额充足。', 'LOAN'),
(10, 'REPAYMENT_OVERDUE', 'IN_APP', '还款逾期通知', '您的贷款(编号: {{loanNo}})第{{period}}期还款已逾期，应还{{amount}}元，请尽快还款以免影响征信。', 'LOAN');
