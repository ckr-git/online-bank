package com.onlinebank.risk.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlinebank.risk.entity.RiskFeatureSnapshot;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;

@Mapper
public interface RiskFeatureSnapshotMapper extends BaseMapper<RiskFeatureSnapshot> {
    @Insert("INSERT INTO t_risk_feature_snapshot(decision_id, features, created_at) " +
            "VALUES(#{decisionId}, CAST(#{features} AS JSONB), #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insertSnapshot(RiskFeatureSnapshot snapshot);
}
