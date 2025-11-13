package com.esb.common.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Table("esb_messages")
public class ESBMessage {

    @Id
    private String id;

    private String messageId;

    private String sourceSystem;

    private String targetSystem;

    private String messageType;

    private String version;

    private Map<String, Object> headers;

    private Object payload;

    private String payloadFormat;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    private LocalDateTime timestamp;

    private LocalDateTime createdDate;

    private LocalDateTime processedDate;

    private String status;

    private String correlationId;

    private Integer priority;

    private Long ttl;

    private Integer retryCount;

    private String errorMessage;

    private Map<String, Object> metadata;

    // Utility methods
    public static ESBMessage create(String messageType, Object payload) {
        return ESBMessage.builder()
                .messageId(java.util.UUID.randomUUID().toString())
                .messageType(messageType)
                .payload(payload)
                .payloadFormat("JSON")
                .timestamp(LocalDateTime.now())
                .createdDate(LocalDateTime.now())
                .status("CREATED")
                .priority(5)
                .retryCount(0)
                .build();
    }

    public ESBMessage withSource(String sourceSystem) {
        this.sourceSystem = sourceSystem;
        return this;
    }

    public ESBMessage withTarget(String targetSystem) {
        this.targetSystem = targetSystem;
        return this;
    }

    public ESBMessage withHeader(String key, Object value) {
        if (headers == null) {
            headers = new java.util.HashMap<>();
        }
        headers.put(key, value);
        return this;
    }

    public ESBMessage withCorrelationId(String correlationId) {
        this.correlationId = correlationId;
        return this;
    }

    public ESBMessage markProcessed() {
        this.status = "PROCESSED";
        this.processedDate = LocalDateTime.now();
        return this;
    }

    public ESBMessage markError(String errorMessage) {
        this.status = "ERROR";
        this.errorMessage = errorMessage;
        return this;
    }
}