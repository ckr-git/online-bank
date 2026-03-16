package com.onlinebank.risk.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BlacklistRequest {
    @NotBlank(message = "类型不能为空")
    private String type;

    @NotBlank(message = "值不能为空")
    private String value;

    private String reason;
    private LocalDateTime expireAt;
}
