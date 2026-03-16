package com.onlinebank.risk.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.risk.entity.RiskDecision;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Mapper;
import java.time.LocalDateTime;

@Mapper
public interface RiskDecisionMapper extends BaseMapper<RiskDecision> {

    @Insert("INSERT INTO t_risk_decision(request_id, user_id, biz_type, biz_id, score, decision, matched_rules, feature_snapshot, created_at) " +
            "VALUES(#{requestId}, #{userId}, #{bizType}, #{bizId}, #{score}, #{decision}, CAST(#{matchedRules} AS JSONB), CAST(#{featureSnapshot} AS JSONB), #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertDecision(RiskDecision decision);

    @Select("SELECT COUNT(*) FROM t_risk_decision WHERE user_id = #{userId} AND biz_type = #{bizType} AND created_at >= #{since}")
    Long countSince(@Param("userId") Long userId, @Param("bizType") String bizType, @Param("since") LocalDateTime since);

    @Select("SELECT COALESCE(SUM((feature_snapshot->>'amount')::NUMERIC), 0) FROM t_risk_decision WHERE user_id = #{userId} AND biz_type = #{bizType} AND created_at >= #{since}")
    BigDecimal sumAmountSince(@Param("userId") Long userId, @Param("bizType") String bizType, @Param("since") LocalDateTime since);
}
