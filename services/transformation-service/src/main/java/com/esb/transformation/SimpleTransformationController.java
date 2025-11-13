package com.esb.transformation;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/transformations")
public class SimpleTransformationController {

    private final Map<String, Map<String, Object>> transformations = new ConcurrentHashMap<>();

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllTransformations() {
        return ResponseEntity.ok(new ArrayList<>(transformations.values()));
    }

    @GetMapping("/{name}")
    public ResponseEntity<Map<String, Object>> getTransformation(@PathVariable String name) {
        Map<String, Object> transformation = transformations.get(name);
        if (transformation != null) {
            return ResponseEntity.ok(transformation);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createTransformation(@RequestBody Map<String, Object> transformation) {
        transformation.put("id", System.currentTimeMillis());
        transformations.put((String) transformation.get("name"), transformation);
        return ResponseEntity.status(201).body(transformation);
    }

    @PostMapping("/transform")
    public ResponseEntity<Map<String, Object>> transformMessage(@RequestBody Map<String, Object> request) {
        String sourceFormat = (String) request.get("sourceFormat");
        String targetFormat = (String) request.get("targetFormat");
        Object payload = request.get("payload");

        Map<String, Object> result = new HashMap<>();
        result.put("originalFormat", sourceFormat);
        result.put("targetFormat", targetFormat);
        result.put("originalPayload", payload);

        // Simple transformation logic
        if ("JSON".equals(sourceFormat) && "TEXT".equals(targetFormat)) {
            result.put("transformedPayload", "Converted to text: " + payload.toString());
        } else if ("TEXT".equals(sourceFormat) && "JSON".equals(targetFormat)) {
            Map<String, String> jsonResult = new HashMap<>();
            jsonResult.put("text", payload.toString());
            result.put("transformedPayload", jsonResult);
        } else {
            result.put("transformedPayload", payload); // Return as-is
        }

        result.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "healthy",
            "service", "transformation-service",
            "timestamp", System.currentTimeMillis()
        ));
    }
}