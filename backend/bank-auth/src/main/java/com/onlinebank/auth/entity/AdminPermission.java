package com.onlinebank.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_admin_permission")
public class AdminPermission extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String permCode;
    private String permName;
    private String resourceType;
    private String description;
}
