package com.naukriphoto.conversionservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageMetadataResponse {

    private String id;
    private String originalName;
    private String fileName;
    private String contentType;
    private Long size;
    private String url;
}