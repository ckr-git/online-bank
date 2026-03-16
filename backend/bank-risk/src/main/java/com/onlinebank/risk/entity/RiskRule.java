package com.onlinebank.risk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_risk_rule")
public class RiskRule extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String ruleCode;
    private String ruleName;
    private String ruleType;
    private String bizType;
    private String conditionExpr;
    private BigDecimal threshold;
    private String action;
    private Integer priority;
    private Integer status;
}
