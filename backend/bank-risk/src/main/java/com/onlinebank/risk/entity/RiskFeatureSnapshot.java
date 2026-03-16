package com.onlinebank.risk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_risk_feature_snapshot")
public class RiskFeatureSnapshot {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long decisionId;
    private String features;
    private LocalDateTime createdAt;
}
