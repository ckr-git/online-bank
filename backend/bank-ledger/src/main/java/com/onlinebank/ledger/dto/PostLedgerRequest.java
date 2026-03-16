package com.onlinebank.ledger.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class PostLedgerRequest {
    @NotBlank(message = "事件ID不能为空")
    private String eventId;

    @NotBlank(message = "业务类型不能为空")
    private String bizType;

    @NotBlank(message = "业务ID不能为空")
    private String bizId;

    private String memo;

    @NotEmpty(message = "分录不能为空")
    @Valid
    private List<LedgerEntryDTO> entries;
}
