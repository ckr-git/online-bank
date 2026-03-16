package com.onlinebank.ledger.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.ledger.entity.AccountingPolicy;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AccountingPolicyMapper extends BaseMapper<AccountingPolicy> {
    @Select("SELECT * FROM t_accounting_policy WHERE biz_type = #{bizType} AND event_type = #{eventType} AND deleted = 0 AND status = 1 LIMIT 1")
    AccountingPolicy findByBizTypeAndEventType(@Param("bizType") String bizType, @Param("eventType") String eventType);
}
