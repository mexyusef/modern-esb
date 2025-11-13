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
public class SIPMessage {

    private String method;

    private String uri;

    private String version;

    private Map<String, String> headers;

    private String body;

    private String callId;

    private String from;

    private String to;

    private String cseq;

    private String via;

    private String maxForwards;

    public static SIPMessage create(String method, String uri, Map<String, String> headers) {
        return SIPMessage.builder()
                .method(method)
                .uri(uri)
                .version("SIP/2.0")
                .headers(headers)
                .build();
    }
}