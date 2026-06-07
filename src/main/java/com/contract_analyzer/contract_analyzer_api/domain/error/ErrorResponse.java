package com.contract_analyzer.contract_analyzer_api.domain.error;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ErrorResponse {

    private String type;
    private String id;
    private String message;

}
