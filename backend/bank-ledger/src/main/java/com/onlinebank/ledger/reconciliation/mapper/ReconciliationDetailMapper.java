package com.onlinebank.ledger.reconciliation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.ledger.reconciliation.entity.ReconciliationDetail;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;

public interface ReconciliationDetailMapper extends BaseMapper<ReconciliationDetail> {

    @Insert("INSERT INTO t_reconciliation_detail(task_id, account_id, account_no, operational_balance, ledger_balance, diff_amount, status, created_at) " +
            "VALUES(#{taskId}, #{accountId}, #{accountNo}, #{operationalBalance}, #{ledgerBalance}, #{diffAmount}, #{status}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertDetail(ReconciliationDetail detail);
}
