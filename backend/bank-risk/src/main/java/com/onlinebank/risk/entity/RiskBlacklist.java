package com.onlinebank.risk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_risk_blacklist")
public class RiskBlacklist extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String type;
    private String value;
    private String reason;
    private LocalDateTime expireAt;
}
