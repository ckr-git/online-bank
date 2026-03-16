package com.onlinebank.ledger.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_accounting_policy")
public class AccountingPolicy extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String bizType;
    private String eventType;
    private String debitAccountCode;
    private String creditAccountCode;
    private String description;
    private Integer status;
}
