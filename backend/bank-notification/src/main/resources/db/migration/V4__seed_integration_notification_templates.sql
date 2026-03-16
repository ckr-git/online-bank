-- 补全跨服务集成域事件对应的通知模板（7条）
INSERT INTO t_notification_template (id, template_code, channel, title_template, content_template, biz_type, status, deleted) VALUES
(11, 'CARD_SUBMITTED',     'IN_APP', '信用卡申请已提交',   '您的信用卡申请已提交，卡片类型: {{cardType}}，额度{{creditLimit}}元，预计1-3个工作日审批完成。', 'CREDIT_CARD', 1, 0),
(12, 'CARD_REPAID',        'IN_APP', '信用卡还款成功',     '您已成功还款{{amount}}元，账单编号: {{billId}}。',                                              'CREDIT_CARD', 1, 0),
(13, 'LOAN_REPAID',        'IN_APP', '贷款还款成功',       '您的贷款(编号: {{loanNo}})第{{period}}期还款{{amount}}元已成功。',                                'LOAN',        1, 0),
(14, 'DEPOSIT_CREATED',    'IN_APP', '定期存款创建成功',   '您已成功创建定期存款，金额{{amount}}元，期限{{term}}个月，年利率{{rate}}%。',                     'DEPOSIT',     1, 0),
(15, 'DEPOSIT_WITHDRAWN',  'IN_APP', '定期存款提前支取',   '您的定期存款已提前支取，到账金额{{amount}}元。',                                                  'DEPOSIT',     1, 0),
(16, 'FINANCE_PURCHASED',  'IN_APP', '理财产品购买成功',   '您已成功购买理财产品「{{productName}}」，投资金额{{amount}}元。',                                 'FINANCE',     1, 0),
(17, 'FINANCE_REDEEMED',   'IN_APP', '理财产品赎回成功',   '您的理财产品已赎回，到账金额{{amount}}元。',                                                     'FINANCE',     1, 0);
