package com.esb.telco.model.protocol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SS7Message {

    private String operation;

    private Map<String, Object> parameters;

    private String sourcePointCode;

    private String destinationPointCode;

    private Integer sio;

    private byte[] payload;

    public static SS7Message create(String operation, Map<String, Object> parameters) {
        return SS7Message.builder()
                .operation(operation)
                .parameters(parameters)
                .build();
    }
}