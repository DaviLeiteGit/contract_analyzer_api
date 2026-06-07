package com.contract_analyzer.contract_analyzer_api.domain.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class ChunkResponse {

    private String type;
    private String id;
    private String delta;
}
