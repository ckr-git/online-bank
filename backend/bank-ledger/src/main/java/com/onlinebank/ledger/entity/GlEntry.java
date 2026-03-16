package com.onlinebank.ledger.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_gl_entry")
public class GlEntry {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long journalId;
    private Long glAccountId;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
    private String currency;
    private String summary;
    private LocalDateTime createdAt;
}
