package com.esb.connector.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Connector {

    private Long id;

    private String name;

    private String type;

    private String config; // Store as JSON string for simplicity

    private String status;

    private String healthCheckUrl;

    private LocalDateTime createdDate;

    private LocalDateTime updatedDate;

    private String createdBy;

    private String updatedBy;

    private Boolean active;

    private String metadata; // Store as JSON string for simplicity

    public static Connector create(String name, String type, ConnectorConfig config) {
        return Connector.builder()
                .name(name)
                .type(type)
                .config(config != null ? config.toString() : null)
                .status("INACTIVE")
                .active(true)
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .build();
    }
}