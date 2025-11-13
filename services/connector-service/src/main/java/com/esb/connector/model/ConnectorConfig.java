package com.esb.connector.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectorConfig {

    private String host;

    private Integer port;

    private String path;

    private Boolean sslEnabled;

    private String username;

    private String password;

    private String apiKey;

    private Map<String, String> headers;

    private Integer timeoutSeconds;

    private Integer retryAttempts;

    private Boolean compressionEnabled;

    private Map<String, Object> properties;

    private String protocolVersion;

    private String encoding;

    public static ConnectorConfig createHttp(String host, Integer port, String path) {
        return ConnectorConfig.builder()
                .host(host)
                .port(port)
                .path(path)
                .sslEnabled(false)
                .timeoutSeconds(30)
                .retryAttempts(3)
                .compressionEnabled(true)
                .encoding("UTF-8")
                .build();
    }

    public static ConnectorConfig createTcp(String host, Integer port) {
        return ConnectorConfig.builder()
                .host(host)
                .port(port)
                .timeoutSeconds(30)
                .retryAttempts(3)
                .encoding("UTF-8")
                .build();
    }

    @Override
    public String toString() {
        return String.format("ConnectorConfig{host='%s', port=%d, path='%s', sslEnabled=%s}",
            host, port, path, sslEnabled);
    }
}