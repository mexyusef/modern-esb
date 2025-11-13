package com.esb.common.model;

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
@Table("message_routes")
public class RoutingRule {

    @Id
    private Long id;

    private String name;

    private String sourcePattern;

    private String targetEndpoint;

    private String messageType;

    private String conditionExpression;

    private String transformationRules;

    private Integer priority;

    private Boolean active;

    private LocalDateTime createdDate;

    private LocalDateTime updatedDate;

    private String createdBy;

    private String updatedBy;

    private Map<String, Object> metadata;
}