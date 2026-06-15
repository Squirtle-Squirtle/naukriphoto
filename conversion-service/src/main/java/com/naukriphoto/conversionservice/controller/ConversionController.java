package com.naukriphoto.conversionservice.controller;

import com.naukriphoto.conversionservice.dto.ConversionRequest;
import com.naukriphoto.conversionservice.dto.ConversionResponse;
import com.naukriphoto.conversionservice.dto.ResizeResponse;
import com.naukriphoto.conversionservice.service.ConversionService;
import com.naukriphoto.conversionservice.service.ImageMathService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/convert")
@RequiredArgsConstructor
public class ConversionController {

    private final ImageMathService imageMathService;
    private final ConversionService conversionService;

    @PostMapping
    public ConversionResponse convert(@RequestBody ConversionRequest request) {
        return imageMathService.convert(request);
    }

    @PostMapping("/resize")
    public ResizeResponse resize(@RequestBody ConversionRequest request) {

        ConversionResponse computed = imageMathService.convert(request);

        String fileName = conversionService.convertToSize(
                request.getImageId(),
                computed.getWidthInPx().intValue(),
                computed.getHeightInPx().intValue()
        );

        return ResizeResponse.builder()
                .fileName(fileName)
                .downloadUrl("http://localhost:8082/files/" + fileName)
                .widthInPx(computed.getWidthInPx())
                .heightInPx(computed.getHeightInPx())
                .build();
    }
}