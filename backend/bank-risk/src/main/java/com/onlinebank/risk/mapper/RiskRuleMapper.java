package com.onlinebank.risk.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.risk.entity.RiskRule;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface RiskRuleMapper extends BaseMapper<RiskRule> {
    @Select("SELECT * FROM t_risk_rule WHERE deleted = 0 AND status = 1 AND (biz_type = #{bizType} OR biz_type = 'ALL') ORDER BY priority ASC, id ASC")
    List<RiskRule> findActiveRulesByBizType(@Param("bizType") String bizType);
}
