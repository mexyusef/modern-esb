package com.esb.connector;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/connectors")
public class SimpleConnectorController {

    private final Map<String, Map<String, Object>> connectors = new ConcurrentHashMap<>();

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllConnectors() {
        return ResponseEntity.ok(new ArrayList<>(connectors.values()));
    }

    @GetMapping("/{name}")
    public ResponseEntity<Map<String, Object>> getConnector(@PathVariable String name) {
        Map<String, Object> connector = connectors.get(name);
        if (connector != null) {
            return ResponseEntity.ok(connector);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createConnector(@RequestBody Map<String, Object> connector) {
        connector.put("id", System.currentTimeMillis());
        connectors.put((String) connector.get("name"), connector);
        return ResponseEntity.status(201).body(connector);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "healthy",
            "service", "connector-service",
            "timestamp", System.currentTimeMillis()
        ));
    }

    @PostMapping("/{name}/send")
    public ResponseEntity<Map<String, Object>> sendMessage(@PathVariable String name, @RequestBody Map<String, Object> message) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "sent");
        response.put("message", "Message sent through connector: " + name);
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}