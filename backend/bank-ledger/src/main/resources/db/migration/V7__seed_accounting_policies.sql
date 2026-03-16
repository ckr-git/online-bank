INSERT INTO t_accounting_policy (id, biz_type, event_type, debit_account_code, credit_account_code, description, status, deleted) VALUES
(1, 'TRANSFER', 'EXECUTE', '1001', '1001', '转账: 借记付款方活期，贷记收款方活期', 1, 0),
(2, 'LOAN', 'DISBURSE', '2001', '1001', '贷款放款: 借记贷款本金(资产增加)，贷记客户活期(入账)', 1, 0),
(3, 'LOAN', 'REPAY_PRINCIPAL', '1001', '2001', '还贷本金: 借记客户活期(扣款)，贷记贷款本金(资产减少)', 1, 0),
(4, 'LOAN', 'REPAY_INTEREST', '1001', '3001', '还贷利息: 借记客户活期(扣款)，贷记利息收入', 1, 0),
(5, 'DEPOSIT', 'CREATE', '1001', '1002', '定期存入: 借记活期(扣款)，贷记定期(增加)', 1, 0),
(6, 'DEPOSIT', 'MATURE', '1002', '1001', '定期到期: 借记定期(减少)，贷记活期(本金返还)', 1, 0),
(7, 'DEPOSIT', 'INTEREST', '4001', '1001', '存款付息: 借记利息支出，贷记客户活期', 1, 0);
