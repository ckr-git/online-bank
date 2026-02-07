package com.onlinebank.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_transaction")
public class Transaction {
    @TableId
    private Long id;
    private String txNo;
    private String fromAccount;
    private String toAccount;
    private BigDecimal amount;
    private Integer txType;
    private Integer status;
    private String remark;
    private LocalDateTime createdAt;
}
