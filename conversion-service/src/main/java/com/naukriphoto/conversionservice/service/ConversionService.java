package com.naukriphoto.conversionservice.service;

import com.naukriphoto.conversionservice.client.ImageServiceClient;
import com.naukriphoto.conversionservice.dto.ImageMetadataResponse;
import lombok.RequiredArgsConstructor;
import org.imgscalr.Scalr;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;

@Service
@RequiredArgsConstructor
public class ConversionService {

    private final ImageServiceClient imageServiceClient;
    private final RestTemplate restTemplate;

    public String convertToSize(String imageId, int widthPx, int heightPx) {

        try {
            ImageMetadataResponse image = imageServiceClient.getImageMetadata(imageId);

            byte[] originalBytes = restTemplate.getForObject(image.getUrl(), byte[].class);

            if (originalBytes == null) {
                throw new RuntimeException("Failed to download image from: " + image.getUrl());
            }

            BufferedImage original = ImageIO.read(new ByteArrayInputStream(originalBytes));

            if (original == null) {
                throw new RuntimeException("Unsupported or unreadable image format");
            }

            BufferedImage resized = Scalr.resize(
                    original,
                    Scalr.Method.QUALITY,
                    Scalr.Mode.FIT_EXACT,
                    widthPx,
                    heightPx
            );

            File uploadsFolder = new File("uploads");
            if (!uploadsFolder.exists()) {
                uploadsFolder.mkdirs();
            }

            String baseName = image.getFileName().replaceAll("\\.[^.]+$", "");
            String newFileName = "converted_" + baseName + ".jpg";
            File outputFile = new File(uploadsFolder, newFileName);

            ImageIO.write(resized, "jpg", outputFile);

            return newFileName;

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Conversion failed", e);
        }
    }
}