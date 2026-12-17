package com.naukriphoto.conversionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResizeResponse {

    private String fileName;
    private String downloadUrl;
    private double widthInPx;
    private double heightInPx;
    private String format;
    private double fileSizeKB;
    private boolean meetsRequirements;
    private String warning;
}