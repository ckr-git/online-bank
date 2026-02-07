package com.onlinebank.account.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_payee")
public class Payee {
    @TableId
    private Long id;
    private Long userId;
    private String payeeName;
    private String payeeAccount;
    private String bankName;
    private LocalDateTime createdAt;
}
