package com.onlinebank.auth.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user")
public class User extends BaseEntity {
    @TableId
    private Long id;
    private String phone;
    private String password;
    private String salt;
    private Integer status;
    private Integer loginFailCount;
    private LocalDateTime lockTime;
}
