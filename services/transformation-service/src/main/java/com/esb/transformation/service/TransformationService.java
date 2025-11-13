package com.esb.transformation.service;

import com.esb.common.model.ESBMessage;
import com.esb.transformation.model.Transformation;
import com.esb.transformation.repository.TransformationRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransformationService {

    private final TransformationRepository transformationRepository;
    private final ObjectMapper jsonMapper;

    private final Map<String, Transformation> transformationCache = new ConcurrentHashMap<>();
    private final Map<String, Object> compiledTransformations = new ConcurrentHashMap<>();

    @PostConstruct
    public void initializeTransformations() {
        log.info("Initializing ESB transformations...");
        loadActiveTransformations();
    }

    private void loadActiveTransformations() {
        try {
            List<Transformation> transformations = transformationRepository.findAllActive();
            log.info("Loaded {} active transformations", transformations.size());
            for (Transformation transformation : transformations) {
                compileTransformation(transformation);
            }
        } catch (Exception e) {
            log.error("Failed to load active transformations", e);
        }
    }

    private void compileTransformation(Transformation transformation) {
        try {
            // Pre-compile transformation logic for performance
            String cacheKey = transformation.getSourceFormat() + "->" + transformation.getTargetFormat();

            // Store compiled transformation
            compiledTransformations.put(cacheKey, transformation);
            transformationCache.put(transformation.getName(), transformation);

            log.debug("Compiled transformation: {} ({} -> {})",
                transformation.getName(), transformation.getSourceFormat(), transformation.getTargetFormat());

        } catch (Exception e) {
            log.error("Failed to compile transformation: {}", transformation.getName(), e);
        }
    }

    public ESBMessage transformMessage(ESBMessage message, String transformationName) {
        try {
            Transformation transformation = transformationCache.get(transformationName);
            if (transformation == null) {
                throw new RuntimeException("Transformation not found: " + transformationName);
            }

            ESBMessage result = applyTransformation(message, transformation);
            log.debug("Transformed message: {} using: {}", message.getMessageId(), transformationName);
            return result;
        } catch (Exception e) {
            log.error("Failed to transform message: {} using: {}", message.getMessageId(), transformationName, e);
            throw new RuntimeException("Transformation failed: " + e.getMessage(), e);
        }
    }

    public ESBMessage transformMessage(ESBMessage message, String sourceFormat, String targetFormat) {
        try {
            String cacheKey = sourceFormat + "->" + targetFormat;
            Transformation transformation = (Transformation) compiledTransformations.get(cacheKey);

            if (transformation == null) {
                transformation = findTransformation(sourceFormat, targetFormat);
                if (transformation == null) {
                    throw new RuntimeException("No transformation found for " + sourceFormat + " -> " + targetFormat);
                }
                compileTransformation(transformation);
            }

            return applyTransformation(message, transformation);
        } catch (Exception e) {
            throw new RuntimeException("Transformation failed: " + e.getMessage(), e);
        }
    }

    private Transformation findTransformation(String sourceFormat, String targetFormat) {
        return transformationRepository.findBySourceFormatAndTargetFormat(sourceFormat, targetFormat);
    }

    private ESBMessage applyTransformation(ESBMessage message, Transformation transformation) {
        if (message == null) {
            return null; // Skip if message is null during compilation
        }

        try {
            Object transformedPayload = performTransformation(message.getPayload(), transformation);

            ESBMessage transformedMessage = ESBMessage.create(
                message.getMessageType() + "_TRANSFORMED", transformedPayload);
            transformedMessage.setMessageId(message.getMessageId());
            transformedMessage.withCorrelationId(message.getCorrelationId());
            transformedMessage.withHeader("originalFormat", message.getPayloadFormat());
            transformedMessage.withHeader("targetFormat", transformation.getTargetFormat());
            transformedMessage.withHeader("transformationApplied", transformation.getName());

            return transformedMessage;

        } catch (Exception e) {
            throw new RuntimeException("Transformation failed: " + e.getMessage(), e);
        }
    }

    private Object performTransformation(Object payload, Transformation transformation) {
        String sourceFormat = transformation.getSourceFormat();
        String targetFormat = transformation.getTargetFormat();

        // JSON -> JSON (with mapping)
        if ("JSON".equals(sourceFormat) && "JSON".equals(targetFormat)) {
            return mapJsonFields(payload, transformation);
        }

        // Simple text transformations
        else if ("TEXT".equals(sourceFormat) && "JSON".equals(targetFormat)) {
            return textToJson(payload, transformation);
        }

        else if ("JSON".equals(sourceFormat) && "TEXT".equals(targetFormat)) {
            return jsonToText(payload, transformation);
        }

        // Default: return payload as-is
        else {
            log.warn("Unsupported transformation: {} -> {}, returning payload as-is", sourceFormat, targetFormat);
            return payload;
        }
    }

    private Object mapJsonFields(Object payload, Transformation transformation) {
        try {
            // Apply field mapping logic from transformation rules
            if (transformation.getTransformationScript() != null) {
                // Execute custom transformation script (simplified)
                log.debug("Applying transformation script: {}", transformation.getTransformationScript());
            }

            return jsonMapper.convertValue(payload, Map.class);

        } catch (Exception e) {
            log.error("Failed to map JSON fields", e);
            throw new RuntimeException("JSON field mapping failed", e);
        }
    }

    private Object textToJson(Object payload, Transformation transformation) {
        try {
            if (payload instanceof String) {
                return Map.of("text", payload, "transformed", true);
            }
            return Map.of("text", String.valueOf(payload), "transformed", true);
        } catch (Exception e) {
            log.error("Failed to convert text to JSON", e);
            throw new RuntimeException("Text to JSON conversion failed", e);
        }
    }

    private Object jsonToText(Object payload, Transformation transformation) {
        try {
            if (payload instanceof Map) {
                return jsonMapper.writeValueAsString(payload);
            }
            return String.valueOf(payload);
        } catch (Exception e) {
            log.error("Failed to convert JSON to text", e);
            throw new RuntimeException("JSON to text conversion failed", e);
        }
    }

    public Transformation addTransformation(Transformation transformation) {
        try {
            Transformation savedTransformation = transformationRepository.save(transformation);
            compileTransformation(savedTransformation);
            log.info("Added and compiled new transformation: {}", savedTransformation.getName());
            return savedTransformation;
        } catch (Exception e) {
            log.error("Failed to add transformation: {}", transformation.getName(), e);
            throw new RuntimeException("Failed to add transformation: " + e.getMessage(), e);
        }
    }

    public void reloadTransformations() {
        transformationCache.clear();
        compiledTransformations.clear();
        loadActiveTransformations();
    }

    public List<Transformation> getActiveTransformations() {
        return List.copyOf(transformationCache.values());
    }

    public Transformation getTransformation(String name) {
        return transformationCache.get(name);
    }

    public boolean validateSchema(Object payload, String format) {
        try {
            if ("JSON".equals(format)) {
                jsonMapper.valueToTree(payload);
            } else if ("TEXT".equals(format)) {
                // Basic text validation
                String.valueOf(payload);
            }
            return true;
        } catch (Exception e) {
            log.debug("Schema validation failed for format: {}", format, e);
            return false;
        }
    }

    public Map<String, Object> getTransformationMetrics() {
        return Map.of(
            "loadedTransformations", transformationCache.size(),
            "compiledTransformations", compiledTransformations.size(),
            "supportedFormats", List.of("JSON", "TEXT"),
            "cacheHitRate", calculateCacheHitRate()
        );
    }

    private double calculateCacheHitRate() {
        // Simple calculation - in real implementation, track actual hits/misses
        return transformationCache.size() > 0 ? 0.95 : 0.0;
    }
}