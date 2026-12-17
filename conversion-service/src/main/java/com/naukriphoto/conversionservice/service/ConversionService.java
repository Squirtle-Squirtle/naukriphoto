package com.naukriphoto.conversionservice.service;

import com.naukriphoto.conversionservice.client.ImageServiceClient;
import com.naukriphoto.conversionservice.dto.ImageMetadataResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversionService {

    private final ImageServiceClient imageServiceClient;
    private final RestTemplate restTemplate;
    private final ImageProcessingService imageProcessingService;

    public ProcessedResult convertToSize(
            String imageId,
            int widthPx,
            int heightPx,
            String format,
            Integer minFileSizeKB,
            Integer maxFileSizeKB
    ) {

        try {
            ImageMetadataResponse image = imageServiceClient.getImageMetadata(imageId);

            byte[] originalBytes = restTemplate.getForObject(
                    Objects.requireNonNull(image.getUrl()),
                    byte[].class
            );

            if (originalBytes == null) {
                throw new RuntimeException("Failed to download image from: " + image.getUrl());
            }

            BufferedImage original = ImageIO.read(new ByteArrayInputStream(originalBytes));

            if (original == null) {
                throw new RuntimeException("Unsupported or unreadable image format");
            }

            ImageProcessingService.ProcessedImage processed =
                    imageProcessingService.process(
                            original,
                            widthPx,
                            heightPx,
                            format,
                            minFileSizeKB,
                            maxFileSizeKB
                    );

            File uploadsFolder = new File("uploads");
            if (!uploadsFolder.exists()) {
                uploadsFolder.mkdirs();
            }

            String extension = "jpeg".equals(processed.format()) ? "jpg" : "png";
            String newFileName = "converted_" + UUID.randomUUID() + "." + extension;
            File outputFile = new File(uploadsFolder, newFileName);

            Files.write(outputFile.toPath(), processed.bytes());

            return new ProcessedResult(
                    newFileName,
                    processed.format(),
                    processed.bytes().length / 1024.0,
                    processed.warning()
            );

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Conversion failed", e);
        }
    }

    public record ProcessedResult(
            String fileName,
            String format,
            double fileSizeKB,
            String warning
    ) {
    }
}