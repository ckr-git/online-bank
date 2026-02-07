package com.onlinebank.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PayeeRequest {
    @NotBlank(message = "收款人姓名不能为空")
    private String payeeName;

    @NotBlank(message = "收款账号不能为空")
    private String payeeAccount;

    @Size(max = 100, message = "银行名称最多100个字符")
    private String bankName;
}
