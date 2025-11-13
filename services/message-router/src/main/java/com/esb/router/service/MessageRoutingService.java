package com.esb.router.service;

import com.esb.common.model.ESBMessage;
import com.esb.common.model.RoutingRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class MessageRoutingService {

    private final Map<String, RoutingRule> routingCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializeRoutes() {
        log.info("Initializing ESB message routes...");
        loadDefaultRoutes();
    }

    private void loadDefaultRoutes() {
        try {
            // Create default routing rules
            RoutingRule defaultRule = RoutingRule.builder()
                .id(1L)
                .name("default-route")
                .sourcePattern("*")
                .targetEndpoint("default-service")
                .messageType("DEFAULT")
                .priority(1)
                .active(true)
                .build();

            routingCache.put(defaultRule.getName(), defaultRule);
            log.info("Loaded default routing rule: {}", defaultRule.getName());
        } catch (Exception e) {
            log.error("Failed to load routing rules", e);
        }
    }

    public ESBMessage routeMessage(ESBMessage message) {
        log.debug("Routing message: {} type: {}", message.getMessageId(), message.getMessageType());

        try {
            RoutingRule rule = findMatchingRule(message);
            if (rule != null) {
                ESBMessage routedMessage = applyRoutingRule(message, rule);
                log.info("Successfully routed message: {} to: {}",
                    message.getMessageId(), routedMessage.getTargetSystem());
                sendToTarget(routedMessage);
                return routedMessage;
            } else {
                log.error("No matching routing rule found for message: {}", message.getMessageId());
                sendToDeadLetter(message.markError("No matching routing rule"));
                return message.markError("No matching routing rule");
            }
        } catch (Exception error) {
            log.error("Failed to route message: {}", message.getMessageId(), error);
            sendToDeadLetter(message.markError(error.getMessage()));
            return message.markError("Routing failed");
        }
    }

    private RoutingRule findMatchingRule(ESBMessage message) {
        return routingCache.values().stream()
            .filter(rule -> rule.getActive() && matchesRule(message, rule))
            .sorted((r1, r2) -> r2.getPriority().compareTo(r1.getPriority()))
            .findFirst()
            .orElse(null);
    }

    private boolean matchesRule(ESBMessage message, RoutingRule rule) {
        return message.getMessageType() != null &&
               message.getMessageType().equals(rule.getMessageType());
    }

    private ESBMessage applyRoutingRule(ESBMessage message, RoutingRule rule) {
        message.setTargetSystem(rule.getTargetEndpoint());
        message.withHeader("routingRule", rule.getName());
        return message;
    }

    private void sendToTarget(ESBMessage message) {
        log.info("Sending message to target: {} -> {}", message.getMessageId(), message.getTargetSystem());
        // Kafka implementation would go here
    }

    private void sendToDeadLetter(ESBMessage message) {
        log.warn("Sending message to dead letter: {} -> {}", message.getMessageId(), message.getErrorMessage());
        // Dead letter queue implementation would go here
    }

    public RoutingRule addRoutingRule(RoutingRule rule) {
        routingCache.put(rule.getName(), rule);
        log.info("Added new routing rule: {}", rule.getName());
        return rule;
    }

    public void reloadRoutingRules() {
        loadDefaultRoutes();
    }

    public List<RoutingRule> getRoutingRules() {
        return new ArrayList<>(routingCache.values());
    }
}