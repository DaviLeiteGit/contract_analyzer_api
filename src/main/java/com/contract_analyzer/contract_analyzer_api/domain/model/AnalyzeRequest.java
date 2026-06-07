package com.contract_analyzer.contract_analyzer_api.domain.model;

import lombok.Data;

@Data
public class AnalyzeRequest {

    private String type;
    private String id;

    private String filename;
    private String mimeType;
    private String fileBase64;

    private String prompt;
}