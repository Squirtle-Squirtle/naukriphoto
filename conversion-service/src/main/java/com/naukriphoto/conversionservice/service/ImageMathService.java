package com.naukriphoto.conversionservice.service;

import com.naukriphoto.conversionservice.dto.ConversionRequest;
import com.naukriphoto.conversionservice.dto.ConversionResponse;
import org.springframework.stereotype.Service;

@Service
public class ImageMathService {

    private static final double CM_TO_INCH = 2.54;

    public ConversionResponse convert(ConversionRequest req) {

        if (req.getWidth() == null || req.getHeight() == null
                || req.getWidth() <= 0 || req.getHeight() <= 0) {
            throw new IllegalArgumentException("Width and height must be greater than zero");
        }
        if (req.getUnit() == null || req.getUnit().isBlank()) {
            throw new IllegalArgumentException("A unit is required");
        }

        int dpi = req.getDpi() == null ? 300 : req.getDpi();

        double wPx = 0, hPx = 0;

        switch (req.getUnit().toLowerCase()) {

            case "px":
                wPx = req.getWidth();
                hPx = req.getHeight();
                break;

            case "cm":
                wPx = (req.getWidth() / CM_TO_INCH) * dpi;
                hPx = (req.getHeight() / CM_TO_INCH) * dpi;
                break;

            case "inch":
                wPx = req.getWidth() * dpi;
                hPx = req.getHeight() * dpi;
                break;

            default:
                throw new IllegalArgumentException("Invalid unit");
        }

        return ConversionResponse.builder()
                .imageId(req.getImageId())
                .widthInPx(wPx)
                .heightInPx(hPx)
                .widthInCm((wPx * CM_TO_INCH) / dpi)
                .heightInCm((hPx * CM_TO_INCH) / dpi)
                .widthInInch(wPx / dpi)
                .heightInInch(hPx / dpi)
                .build();
    }
}
