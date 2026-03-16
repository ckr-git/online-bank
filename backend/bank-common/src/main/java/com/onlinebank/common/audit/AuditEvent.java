package com.onlinebank.common.audit;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_audit_event")
public class AuditEvent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String userType;
    private String action;
    private String resourceType;
    private String resourceId;
    private String detail;
    private String ip;
    private String device;
    private String requestId;
    private LocalDateTime createdAt;
}
