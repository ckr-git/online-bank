package com.onlinebank.risk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_risk_decision")
public class RiskDecision {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String requestId;
    private Long userId;
    private String bizType;
    private String bizId;
    private BigDecimal score;
    private String decision;
    private String matchedRules;
    private String featureSnapshot;
    private LocalDateTime createdAt;
}
