package com.contract_analyzer.contract_analyzer_api.application.service;

import com.contract_analyzer.contract_analyzer_api.domain.model.AnalyzeRequest;
import com.contract_analyzer.contract_analyzer_api.domain.model.ChunkResponse;
import com.contract_analyzer.contract_analyzer_api.domain.error.ErrorResponse;
import com.contract_analyzer.contract_analyzer_api.domain.model.DoneResponse;
import com.contract_analyzer.contract_analyzer_api.domain.model.StatusResponse;
import com.contract_analyzer.contract_analyzer_api.infrastructure.http.PythonApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class ContractAnalysisService {

    private final PythonApiClient pythonApiClient;
    private final ObjectMapper mapper;

    @Async
    public void process(
            WebSocketSession session,
            AnalyzeRequest request) throws IOException {

        try {

            sendStatus(
                    session,
                    request.getId(),
                    "uploading"
            );

            String summary =
                    pythonApiClient.summarize(
                            request
                    );

            sendChunk(
                    session,
                    request.getId(),
                    summary
            );

            sendDone(
                    session,
                    request.getId()
            );

        } catch (Exception ex) {

            sendError(
                    session,
                    request.getId(),
                    ex.getMessage()
            );
        }
    }
    private void sendStatus(
            WebSocketSession session,
            String id,
            String stage) throws IOException {

        StatusResponse response =
                StatusResponse.builder()
                        .type("status")
                        .id(id)
                        .stage(stage)
                        .build();

        session.sendMessage(
                new TextMessage(
                        mapper.writeValueAsString(response)
                )
        );
    }

    private void sendChunk(
            WebSocketSession session,
            String id,
            String delta) throws IOException {

        ChunkResponse response =
                ChunkResponse.builder()
                        .type("chunk")
                        .id(id)
                        .delta(delta)
                        .build();

        session.sendMessage(
                new TextMessage(
                        mapper.writeValueAsString(response)
                )
        );
    }

    private void sendDone(
            WebSocketSession session,
            String id) throws IOException {

        DoneResponse response =
                DoneResponse.builder()
                        .type("done")
                        .id(id)
                        .build();

        session.sendMessage(
                new TextMessage(
                        mapper.writeValueAsString(response)
                )
        );
    }

    private void sendError(
            WebSocketSession session,
            String id,
            String message) throws IOException {

        ErrorResponse response =
                ErrorResponse.builder()
                        .type("error")
                        .id(id)
                        .message(message)
                        .build();

        session.sendMessage(
                new TextMessage(
                        mapper.writeValueAsString(response)
                )
        );
    }
}
