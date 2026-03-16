package com.onlinebank.ledger.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_gl_account")
public class GlAccount extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String accountCode;
    private String accountName;
    private String accountType;
    private Long parentId;
    private Short level;
    private String currency;
    private Integer status;
}
