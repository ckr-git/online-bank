package com.onlinebank.risk.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.risk.entity.RiskBlacklist;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface RiskBlacklistMapper extends BaseMapper<RiskBlacklist> {
    @Select("SELECT * FROM t_risk_blacklist WHERE deleted = 0 AND type = #{type} AND value = #{value} AND (expire_at IS NULL OR expire_at > CURRENT_TIMESTAMP) LIMIT 1")
    RiskBlacklist findByTypeAndValue(@Param("type") String type, @Param("value") String value);
}
