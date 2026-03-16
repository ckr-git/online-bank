package com.onlinebank.reporting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_report_snapshot")
public class ReportSnapshot {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String snapshotType;
    private LocalDate bizDate;
    private String data;
    private LocalDateTime createdAt;
}
