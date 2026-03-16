package com.onlinebank.notification.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_notification_message")
public class NotificationMessage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String channel;
    private String title;
    private String content;
    private Integer status;
    private String bizType;
    private String bizId;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
}
