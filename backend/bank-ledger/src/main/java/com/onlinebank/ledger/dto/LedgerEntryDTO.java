package com.onlinebank.ledger.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class LedgerEntryDTO {
    @NotBlank(message = "科目编码不能为空")
    private String glAccountCode;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
    private String summary;
}
