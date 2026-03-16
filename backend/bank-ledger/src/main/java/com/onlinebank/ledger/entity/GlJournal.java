package com.onlinebank.ledger.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("t_gl_journal")
public class GlJournal {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String journalNo;
    private String eventId;
    private String bizType;
    private String bizId;
    private LocalDate postDate;
    private String memo;
    private String status;
    private Long createdBy;
    private LocalDateTime createdAt;
}
