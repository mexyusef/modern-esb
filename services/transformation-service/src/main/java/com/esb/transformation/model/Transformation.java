package com.esb.transformation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transformation {

    private Long id;

    private String name;

    private String sourceFormat;

    private String targetFormat;

    private String transformationScript;

    private String schemaValidation;

    private String version;

    private Boolean active;

    private LocalDateTime createdDate;

    private LocalDateTime updatedDate;

    private String createdBy;

    private String updatedBy;

    private String metadata;

    public static Transformation create(String name, String sourceFormat, String targetFormat) {
        return Transformation.builder()
                .name(name)
                .sourceFormat(sourceFormat)
                .targetFormat(targetFormat)
                .active(true)
                .version("1.0")
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .build();
    }
}