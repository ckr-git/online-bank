INSERT INTO t_risk_rule (id, rule_code, rule_name, rule_type, biz_type, condition_expr, threshold, action, priority, status, deleted) VALUES
(1, 'BLACKLIST_CHECK', '用户黑名单检查', 'HARD', 'ALL', '{"check":"BLACKLIST"}', NULL, 'BLOCK', 1, 1, 0),
(2, 'IP_BLACKLIST_CHECK', 'IP黑名单检查', 'GEO', 'ALL', '{"check":"IP_BLACKLIST"}', NULL, 'BLOCK', 2, 1, 0),
(3, 'DEVICE_BLACKLIST_CHECK', '设备黑名单检查', 'DEVICE', 'ALL', '{"check":"DEVICE_BLACKLIST"}', NULL, 'BLOCK', 3, 1, 0),
(4, 'SINGLE_TRANSFER_50K', '单笔转账超5万', 'THRESHOLD', 'TRANSFER', '{"metric":"amount"}', 50000.00, 'REVIEW', 10, 1, 0),
(5, 'DAILY_TRANSFER_200K', '日累计转账超20万', 'THRESHOLD', 'TRANSFER', '{"metric":"dailyAmount"}', 200000.00, 'REVIEW', 11, 1, 0),
(6, 'MONTHLY_TRANSFER_1M', '月累计转账超100万', 'THRESHOLD', 'TRANSFER', '{"metric":"monthlyAmount"}', 1000000.00, 'REVIEW', 12, 1, 0),
(7, 'HOURLY_FREQ_10', '1小时转账超10次', 'FREQUENCY', 'TRANSFER', '{"metric":"hourlyCount"}', 10.00, 'REVIEW', 20, 1, 0),
(8, 'LOAN_AMOUNT_500K', '贷款超50万', 'THRESHOLD', 'LOAN', '{"metric":"amount"}', 500000.00, 'REVIEW', 30, 1, 0);
