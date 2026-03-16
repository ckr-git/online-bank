package com.onlinebank.ledger.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AccountingPolicyRequest {
    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    @NotBlank(message = "事件类型不能为空")
    private String eventType;

    @NotBlank(message = "借方科目不能为空")
    private String debitAccountCode;

    @NotBlank(message = "贷方科目不能为空")
    private String creditAccountCode;

    private String description;
}
