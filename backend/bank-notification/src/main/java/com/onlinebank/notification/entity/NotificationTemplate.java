package com.onlinebank.notification.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.onlinebank.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_notification_template")
public class NotificationTemplate extends BaseEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String templateCode;
    private String channel;
    private String titleTemplate;
    private String contentTemplate;
    private String bizType;
    private Integer status;
}
