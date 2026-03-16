package com.onlinebank.common.saga;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_saga_step")
public class SagaStep {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long sagaInstanceId;
    private Integer stepOrder;
    private String stepName;
    private String status;
    private String requestPayload;
    private String responsePayload;
    private String compensatePayload;
    private String errorMessage;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_EXECUTING = "EXECUTING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_COMPENSATED = "COMPENSATED";
}
