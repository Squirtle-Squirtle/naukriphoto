package com.naukriphoto.conversionservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConversionResponse {

    private String imageId;

    private Double widthInPx;
    private Double heightInPx;

    private Double widthInCm;
    private Double heightInCm;

    private Double widthInInch;
    private Double heightInInch;
}
