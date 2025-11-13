package com.esb.telco.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TelcoProtocol {

    private Long id;

    private String protocolName;

    private String version;

    private String configuration;

    private String supportedOperations; // Store as JSON string for simplicity

    private Boolean active;

    private LocalDateTime createdDate;

    private String createdBy;

    private String metadata;

    public static TelcoProtocol create(String protocolName, String version, String operations) {
        return TelcoProtocol.builder()
                .protocolName(protocolName)
                .version(version)
                .supportedOperations(operations)
                .active(true)
                .createdDate(LocalDateTime.now())
                .build();
    }
}