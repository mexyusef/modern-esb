package com.esb.connector.service;

import com.esb.common.model.ESBMessage;
import com.esb.connector.model.Connector;
import com.esb.connector.model.ConnectorConfig;
import com.esb.connector.repository.ConnectorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConnectorService {

    private final ConnectorRepository connectorRepository;
    private final Map<String, Connector> activeConnectors = new ConcurrentHashMap<>();
    private final RestTemplate restTemplate = new RestTemplate();

    @PostConstruct
    public void initializeConnectors() {
        log.info("Initializing ESB connectors...");
        loadActiveConnectors();
    }

    private void loadActiveConnectors() {
        try {
            List<Connector> connectors = connectorRepository.findAllActive();
            log.info("Loaded {} active connectors", connectors.size());
            for (Connector connector : connectors) {
                activateConnector(connector);
            }
        } catch (Exception e) {
            log.error("Failed to load active connectors", e);
        }
    }

    private void activateConnector(Connector connector) {
        try {
            switch (connector.getType()) {
                case "HTTP":
                    activateHttpConnector(connector);
                    break;
                case "TCP":
                    activateTcpConnector(connector);
                    break;
                case "UDP":
                    activateUdpConnector(connector);
                    break;
                case "WEBSOCKET":
                    activateWebSocketConnector(connector);
                    break;
                default:
                    log.warn("Unsupported connector type: {}", connector.getType());
            }

            activeConnectors.put(connector.getName(), connector);
            log.info("Activated connector: {} ({})", connector.getName(), connector.getType());

        } catch (Exception e) {
            log.error("Failed to activate connector: {}", connector.getName(), e);
        }
    }

    private void activateHttpConnector(Connector connector) {
        try {
            // For simplicity, create a default config since we stored config as string
            ConnectorConfig config = ConnectorConfig.createHttp("localhost", 8080, "/api");
            log.info("HTTP connector configured for {}: {}:{}",
                connector.getName(), config.getHost(), config.getPort());
        } catch (Exception e) {
            log.warn("Failed to parse config for connector: {}, using default", connector.getName());
        }
    }

    private void activateTcpConnector(Connector connector) {
        // TCP connector implementation
        log.info("TCP connector configured for {}: {}:{}",
            connector.getName(), "localhost", "8080");
    }

    private void activateUdpConnector(Connector connector) {
        // UDP connector implementation
        log.info("UDP connector configured for {}: {}:{}",
            connector.getName(), "localhost", "8080");
    }

    private void activateWebSocketConnector(Connector connector) {
        // WebSocket connector implementation
        log.info("WebSocket connector configured for {}: {}:{}",
            connector.getName(), "localhost", "8080");
    }

    public ESBMessage sendMessage(ESBMessage message, String connectorName) {
        try {
            Connector connector = activeConnectors.get(connectorName);
            if (connector == null) {
                throw new RuntimeException("Connector not found: " + connectorName);
            }

            return sendMessageThroughConnector(message, connector);
        } catch (Exception e) {
            log.error("Failed to send message via connector: {}", connectorName, e);
            throw new RuntimeException("Failed to send message: " + e.getMessage(), e);
        }
    }

    private ESBMessage sendMessageThroughConnector(ESBMessage message, Connector connector) {
        switch (connector.getType()) {
            case "HTTP":
                return sendHttpMessage(message, connector);
            case "TCP":
                return sendTcpMessage(message, connector);
            case "WEBSOCKET":
                return sendWebSocketMessage(message, connector);
            default:
                throw new RuntimeException("Unsupported connector type: " + connector.getType());
        }
    }

    private ESBMessage sendHttpMessage(ESBMessage message, Connector connector) {
        try {
            String url = buildUrl(connector, message);
            log.info("Sending HTTP message to {}: {}", connector.getName(), url);

            // Simulate HTTP communication
            ESBMessage response = ESBMessage.create("HTTP_RESPONSE", "Message received");
            response.withCorrelationId(message.getMessageId());
            return response.markProcessed();
        } catch (Exception e) {
            throw new RuntimeException("HTTP message failed: " + e.getMessage(), e);
        }
    }

    private ESBMessage sendTcpMessage(ESBMessage message, Connector connector) {
        // TCP message implementation
        log.info("Sending TCP message to {}:{}",
            "localhost", "8080");

        ESBMessage response = ESBMessage.create("TCP_RESPONSE", "Message received");
        response.withCorrelationId(message.getMessageId());
        return response.markProcessed();
    }

    private ESBMessage sendWebSocketMessage(ESBMessage message, Connector connector) {
        // WebSocket message implementation
        log.info("Sending WebSocket message to {}: {}:{}",
            connector.getName(), "localhost", "8080");

        ESBMessage response = ESBMessage.create("WEBSOCKET_RESPONSE", "Message received");
        response.withCorrelationId(message.getMessageId());
        return response.markProcessed();
    }

    private String buildUrl(Connector connector, ESBMessage message) {
        String baseUrl = String.format("http://%s:%d",
            "localhost", 8080);

        baseUrl += "/api";

        return baseUrl;
    }

    public Connector addConnector(Connector connector) {
        try {
            Connector savedConnector = connectorRepository.save(connector);
            activateConnector(savedConnector);
            log.info("Added and activated new connector: {}", savedConnector.getName());
            return savedConnector;
        } catch (Exception e) {
            log.error("Failed to add connector: {}", connector.getName(), e);
            throw new RuntimeException("Failed to add connector: " + e.getMessage(), e);
        }
    }

    public void deactivateConnector(String connectorName) {
        Connector connector = activeConnectors.remove(connectorName);
        if (connector != null) {
            log.info("Deactivated connector: {}", connectorName);
        }
    }

    public List<Connector> getAllConnectors() {
        return List.copyOf(activeConnectors.values());
    }

    public Connector getConnectorByName(String name) {
        return activeConnectors.get(name);
    }

    public Map<String, Object> getConnectorStats(String connectorName) {
        Connector connector = activeConnectors.get(connectorName);
        if (connector != null) {
            return Map.of(
                "name", connector.getName(),
                "type", connector.getType(),
                "status", "ACTIVE",
                "lastActivity", System.currentTimeMillis()
            );
        } else {
            return Map.of(
                "name", connectorName,
                "status", "NOT_FOUND"
            );
        }
    }
}