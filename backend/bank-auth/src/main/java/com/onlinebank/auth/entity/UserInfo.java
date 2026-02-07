package com.onlinebank.auth.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user_info")
public class UserInfo extends BaseEntity {
    @TableId
    private Long id;
    private Long userId;
    private String realName;
    private String idCard;
    private String idCardHash;
}
