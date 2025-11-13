package com.esb.telco;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/protocols")
public class SimpleTelcoProtocolController {

    private final Map<String, Map<String, Object>> protocols = new ConcurrentHashMap<>();

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllProtocols() {
        return ResponseEntity.ok(new ArrayList<>(protocols.values()));
    }

    @GetMapping("/{name}")
    public ResponseEntity<Map<String, Object>> getProtocol(@PathVariable String name) {
        Map<String, Object> protocol = protocols.get(name);
        if (protocol != null) {
            return ResponseEntity.ok(protocol);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createProtocol(@RequestBody Map<String, Object> protocol) {
        protocol.put("id", System.currentTimeMillis());
        protocols.put((String) protocol.get("protocolName"), protocol);
        return ResponseEntity.status(201).body(protocol);
    }

    @PostMapping("/{name}/process")
    public ResponseEntity<Map<String, Object>> processMessage(@PathVariable String name, @RequestBody Map<String, Object> message) {
        Map<String, Object> result = new HashMap<>();
        result.put("protocol", name);
        result.put("status", "processed");
        result.put("message", "Message processed using " + name + " protocol");
        result.put("originalMessage", message);
        result.put("timestamp", System.currentTimeMillis());

        // Add protocol-specific processing
        switch (name.toUpperCase()) {
            case "SS7":
                result.put("operation", "SS7 signaling operation");
                break;
            case "DIAMETER":
                result.put("applicationId", " Diameter application");
                break;
            case "SIP":
                result.put("callId", "sip-call-" + System.currentTimeMillis());
                break;
            default:
                result.put("operation", "generic protocol processing");
        }

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{name}/health")
    public ResponseEntity<Map<String, Object>> getProtocolHealth(@PathVariable String name) {
        Map<String, Object> protocol = protocols.get(name);
        if (protocol != null) {
            return ResponseEntity.ok(Map.of(
                "name", name,
                "status", "ACTIVE",
                "lastActivity", System.currentTimeMillis()
            ));
        } else {
            return ResponseEntity.ok(Map.of(
                "name", name,
                "status", "NOT_FOUND"
            ));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "healthy",
            "service", "telco-protocol-service",
            "timestamp", System.currentTimeMillis()
        ));
    }
}