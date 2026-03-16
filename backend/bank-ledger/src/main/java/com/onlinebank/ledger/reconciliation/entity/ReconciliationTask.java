package com.onlinebank.ledger.reconciliation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_reconciliation_task")
public class ReconciliationTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String reconType;
    private LocalDate bizDate;
    private String status;
    private Integer totalCount;
    private Integer matchCount;
    private Integer diffCount;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private String errorMsg;
    private LocalDateTime createdAt;
}
