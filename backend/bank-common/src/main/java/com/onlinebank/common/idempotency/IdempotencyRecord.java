package com.onlinebank.common.idempotency;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_idempotency_record")
public class IdempotencyRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String requestId;
    private String bizType;
    private Long userId;
    private String result;
    private LocalDateTime createdAt;
    private LocalDateTime expireAt;
}
