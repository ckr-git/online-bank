INSERT INTO t_gl_account (id, account_code, account_name, account_type, parent_id, level, currency, status, deleted) VALUES
(1, '1001', '客户活期存款', 'LIABILITY', NULL, 1, 'CNY', 1, 0),
(2, '1002', '客户定期存款', 'LIABILITY', NULL, 1, 'CNY', 1, 0),
(3, '2001', '贷款本金', 'ASSET', NULL, 1, 'CNY', 1, 0),
(4, '2002', '应收利息', 'ASSET', NULL, 1, 'CNY', 1, 0),
(5, '3001', '利息收入', 'INCOME', NULL, 1, 'CNY', 1, 0),
(6, '3002', '手续费收入', 'INCOME', NULL, 1, 'CNY', 1, 0),
(7, '4001', '利息支出', 'EXPENSE', NULL, 1, 'CNY', 1, 0),
(8, '5001', '内部往来', 'LIABILITY', NULL, 1, 'CNY', 1, 0);
