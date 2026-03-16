package com.onlinebank.common.saga;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_saga_instance")
public class SagaInstance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sagaType;
    private String bizId;
    private String status;
    private Integer currentStep;
    private Integer totalSteps;
    private String payload;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_COMPENSATING = "COMPENSATING";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_FAILED = "FAILED";
}
