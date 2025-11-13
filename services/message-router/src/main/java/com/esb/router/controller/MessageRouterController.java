package com.esb.router.controller;

import com.esb.common.model.ESBMessage;
import com.esb.common.model.RoutingRule;
import com.esb.router.service.MessageRoutingService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/router")
@RequiredArgsConstructor
public class MessageRouterController {

    private final MessageRoutingService messageRoutingService;
    private final MeterRegistry meterRegistry;

    @PostMapping("/messages")
    public ResponseEntity<ESBMessage> routeMessage(@Valid @RequestBody ESBMessage message) {
        meterRegistry.counter("esb.messages.received", "type", message.getMessageType()).increment();

        try {
            ESBMessage routedMessage = messageRoutingService.routeMessage(message);
            meterRegistry.counter("esb.messages.processed", "type", message.getMessageType()).increment();
            return ResponseEntity.ok(routedMessage);
        } catch (Exception error) {
            meterRegistry.counter("esb.messages.failed", "type", message.getMessageType()).increment();
            log.error("Failed to route message: {}", message.getMessageId(), error);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(message.markError(error.getMessage()));
        }
    }

    @GetMapping("/messages/{messageId}")
    public ResponseEntity<ESBMessage> getMessageStatus(@PathVariable String messageId) {
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/routes")
    public ResponseEntity<RoutingRule> addRoutingRule(@Valid @RequestBody RoutingRule rule) {
        try {
            RoutingRule savedRule = messageRoutingService.addRoutingRule(rule);
            meterRegistry.counter("esb.routes.created").increment();
            return ResponseEntity.status(HttpStatus.CREATED).body(savedRule);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/routes")
    public Object getRoutingRules() {
        return messageRoutingService.getRoutingRules();
    }

    @PostMapping("/reload")
    public ResponseEntity<Map<String, String>> reloadRoutes() {
        messageRoutingService.reloadRoutingRules();
        meterRegistry.counter("esb.routes.reloaded").increment();
        return ResponseEntity.ok(Map.of("status", "success", "message", "Routing rules reloaded"));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "healthy",
            "service", "message-router",
            "timestamp", System.currentTimeMillis()
        ));
    }

    @GetMapping("/metrics")
    public ResponseEntity<Map<String, Object>> getMetrics() {
        var processedCounter = meterRegistry.find("esb.messages.processed").counter();
        var receivedCounter = meterRegistry.find("esb.messages.received").counter();
        var failedCounter = meterRegistry.find("esb.messages.failed").counter();
        var createdCounter = meterRegistry.find("esb.routes.created").counter();
        var reloadedCounter = meterRegistry.find("esb.routes.reloaded").counter();

        return ResponseEntity.ok(Map.of(
            "messagesProcessed", processedCounter != null ? processedCounter.count() : 0.0,
            "messagesReceived", receivedCounter != null ? receivedCounter.count() : 0.0,
            "messagesFailed", failedCounter != null ? failedCounter.count() : 0.0,
            "routesCreated", createdCounter != null ? createdCounter.count() : 0.0,
            "routesReloaded", reloadedCounter != null ? reloadedCounter.count() : 0.0
        ));
    }
}