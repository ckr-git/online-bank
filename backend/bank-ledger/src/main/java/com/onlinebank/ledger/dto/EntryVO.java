package com.onlinebank.ledger.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class EntryVO {
    private Long entryId;
    private String accountCode;
    private String accountName;
    private BigDecimal debitAmount;
    private BigDecimal creditAmount;
    private String summary;
}
