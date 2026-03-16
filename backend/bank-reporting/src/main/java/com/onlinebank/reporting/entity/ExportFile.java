package com.onlinebank.reporting.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_export_file")
public class ExportFile {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String reportType;
    private String format;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
}
