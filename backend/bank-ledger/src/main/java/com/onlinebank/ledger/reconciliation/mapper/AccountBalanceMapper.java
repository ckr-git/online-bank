package com.onlinebank.ledger.reconciliation.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface AccountBalanceMapper {

    @Select("SELECT id, account_no, balance FROM t_account WHERE deleted = 0 AND status = 1")
    List<Map<String, Object>> findAllActiveAccounts();

    @Select("SELECT COALESCE(available_balance, 0) FROM t_balance_projection WHERE account_id = #{accountId} AND gl_account_id = (SELECT id FROM t_gl_account WHERE account_code = '1001' LIMIT 1)")
    BigDecimal getLedgerBalance(Long accountId);
}
