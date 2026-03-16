package com.onlinebank.reporting.dto;

import lombok.Data;

import java.util.Map;

@Data
public class ExportRequest {
    private String reportType;
    private String format;
    private Map<String, Object> params;
}
