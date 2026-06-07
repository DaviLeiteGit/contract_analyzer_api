package com.contract_analyzer.contract_analyzer_api.infrastructure.http;

import com.contract_analyzer.contract_analyzer_api.domain.model.AnalyzeRequest;
import com.contract_analyzer.contract_analyzer_api.domain.model.PythonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class PythonApiClient {

    private final WebClient.Builder builder;

    public String summarize(AnalyzeRequest request) {

        return builder
                .baseUrl("http://localhost:8000")
                .build()
                .post()
                .uri("/summarize")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(PythonResponse.class)
                .block()
                .getSummary();
    }
}