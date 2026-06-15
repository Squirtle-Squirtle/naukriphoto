package com.naukriphoto.conversionservice.service;

import org.imgscalr.Scalr;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class ImageProcessingService {

    public BufferedImage resizeImage(BufferedImage original, int targetWidth, int targetHeight) {

        return Scalr.resize(
                original,
                Scalr.Method.QUALITY,
                Scalr.Mode.FIT_EXACT,
                targetWidth,
                targetHeight
        );
    }
}