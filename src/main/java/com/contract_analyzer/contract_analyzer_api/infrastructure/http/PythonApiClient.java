package com.contract_analyzer.contract_analyzer_api.infrastructure.http;

import com.contract_analyzer.contract_analyzer_api.domain.model.AnalyzeRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;


@Service
@RequiredArgsConstructor
public class PythonApiClient {

    private final WebClient.Builder builder;

    public Flux<String> summarize(AnalyzeRequest request) {

        return builder
                .baseUrl("http://localhost:8000")
                .build()
                .post()
                .uri("/analyze")
                .bodyValue(request)
                .retrieve()
                .bodyToFlux(String.class);
    }
}