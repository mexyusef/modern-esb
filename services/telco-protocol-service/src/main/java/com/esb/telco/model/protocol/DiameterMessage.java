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
public class DiameterMessage {

    private Integer commandCode;

    private String applicationId;

    private Integer hopByHopId;

    private Integer endToEndId;

    private Map<String, Object> avps;

    private Boolean requestFlag;

    private Boolean proxiableFlag;

    private Boolean errorFlag;

    private Boolean retransmitFlag;

    public static DiameterMessage create(Integer commandCode, String applicationId, Map<String, Object> avps) {
        return DiameterMessage.builder()
                .commandCode(commandCode)
                .applicationId(applicationId)
                .avps(avps)
                .requestFlag(true)
                .build();
    }
}