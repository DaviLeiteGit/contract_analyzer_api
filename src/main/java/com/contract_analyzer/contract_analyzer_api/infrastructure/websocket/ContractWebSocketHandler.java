package com.contract_analyzer.contract_analyzer_api.infrastructure.websocket;

import com.contract_analyzer.contract_analyzer_api.application.service.ContractAnalysisService;
import com.contract_analyzer.contract_analyzer_api.domain.model.AnalyzeRequest;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class ContractWebSocketHandler
        extends TextWebSocketHandler {

    private final ObjectMapper mapper;
    private final SessionManager sessionManager;
    private final ContractAnalysisService service;

    @PostConstruct
    public void init() {
        log.info("ContractWebSocketHandler carregado");
    }

    @Override
    public void afterConnectionEstablished(
            WebSocketSession session) {
        log.info("Cliente conectado: {}", session.getId());
        sessionManager.add(session);
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message)
            throws Exception {
        log.info("Mensagem recebida: {}", message.getPayload());
        AnalyzeRequest request =
                mapper.readValue(
                        message.getPayload(),
                        AnalyzeRequest.class
                );

        if ("analyze".equals(request.getType())) {
            log.info("Recebido: {}", message.getPayload());

            session.sendMessage(
                    new TextMessage("""
        {
            "type":"status",
            "id":"teste",
            "stage":"backend recebeu"
        }
        """)
            );
            service.process(
                    session,
                    request
            );
        }
    }

    @Override
    public void handleTransportError(
            WebSocketSession session,
            Throwable exception) {

        log.error(
                "Erro websocket",
                exception
        );
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {

        log.info(
                "Cliente desconectado: {} - {}",
                session.getId(),
                status
        );

        sessionManager.remove(session);
    }
}