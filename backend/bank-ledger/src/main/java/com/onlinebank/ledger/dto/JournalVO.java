package com.onlinebank.ledger.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class JournalVO {
    private Long journalId;
    private String journalNo;
    private String bizType;
    private String bizId;
    private LocalDate postDate;
    private String memo;
    private String status;
    private List<EntryVO> entries;
    private LocalDateTime createdAt;
}
