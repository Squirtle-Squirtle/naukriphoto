package com.naukriphoto.conversionservice.dto;

import lombok.Data;

@Data
public class ConversionRequest {

    private String imageId;

    private Double width;   // input value
    private Double height;

    private String unit;    // "px", "cm", "inch"

    private Integer dpi;    // optional, default 300
}