package com.naukriphoto.conversionservice.service;

import org.imgscalr.Scalr;
import org.springframework.stereotype.Service;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Iterator;
import java.util.Locale;

@Service
public class ImageProcessingService {

    public ProcessedImage process(
            BufferedImage original,
            int targetWidth,
            int targetHeight,
            String format,
            Integer minFileSizeKB,
            Integer maxFileSizeKB
    ) {
        BufferedImage cropped = cropToAspectRatio(original, targetWidth, targetHeight);
        BufferedImage resized = Scalr.resize(
                cropped,
                Scalr.Method.QUALITY,
                Scalr.Mode.FIT_EXACT,
                targetWidth,
                targetHeight
        );

        String normalizedFormat = normalizeFormat(format);
        Integer maxBytes = maxFileSizeKB == null ? null : maxFileSizeKB * 1024;
        Integer minBytes = minFileSizeKB == null ? null : minFileSizeKB * 1024;

        if (minBytes != null && maxBytes != null && minBytes > maxBytes) {
            throw new IllegalArgumentException("Minimum file size cannot exceed maximum file size");
        }

        byte[] bytes;
        float quality = 0.92f;
        String warning = null;

        if ("jpeg".equals(normalizedFormat)) {
            bytes = encodeJpeg(resized, quality);
            if (maxBytes != null && bytes.length > maxBytes) {
                float low = 0.30f;
                float high = quality;
                byte[] best = bytes;
                for (int i = 0; i < 12; i++) {
                    float middle = (low + high) / 2f;
                    byte[] candidate = encodeJpeg(resized, middle);
                    if (candidate.length <= maxBytes) {
                        best = candidate;
                        low = middle;
                    } else {
                        high = middle;
                    }
                }
                bytes = best;
            }
            quality = findQualityForSize(resized, maxBytes, minBytes);
            bytes = encodeJpeg(resized, quality);
            if (maxBytes != null && bytes.length > maxBytes) {
                throw new IllegalArgumentException(
                        "The requested dimensions cannot meet the maximum file size"
                );
            }
            if (minBytes != null && bytes.length < minBytes) {
                warning = "The generated image is below the configured minimum file size.";
            }
        } else {
            bytes = encodePng(resized);
            if (maxBytes != null && bytes.length > maxBytes) {
                throw new IllegalArgumentException(
                        "PNG output cannot meet the requested maximum file size at these dimensions"
                );
            }
            if (minBytes != null && bytes.length < minBytes) {
                warning = "The generated image is below the configured minimum file size.";
            }
        }

        return new ProcessedImage(bytes, normalizedFormat, warning);
    }

    private BufferedImage cropToAspectRatio(
            BufferedImage original,
            int targetWidth,
            int targetHeight
    ) {
        double targetRatio = (double) targetWidth / targetHeight;
        double sourceRatio = (double) original.getWidth() / original.getHeight();
        if (Math.abs(sourceRatio - targetRatio) < 0.0001) {
            return original;
        }

        int cropWidth = original.getWidth();
        int cropHeight = original.getHeight();
        if (sourceRatio > targetRatio) {
            cropWidth = Math.max(
                    1,
                    Math.min(
                            original.getWidth(),
                            (int) Math.round(original.getHeight() * targetRatio)
                    )
            );
        } else {
            cropHeight = Math.max(
                    1,
                    Math.min(
                            original.getHeight(),
                            (int) Math.round(original.getWidth() / targetRatio)
                    )
            );
        }

        int x = (original.getWidth() - cropWidth) / 2;
        int y = (original.getHeight() - cropHeight) / 2;
        return Scalr.crop(original, x, y, cropWidth, cropHeight);
    }

    private float findQualityForSize(
            BufferedImage image,
            Integer maxBytes,
            Integer minBytes
    ) {
        float low = 0.30f;
        float high = 0.92f;
        float best = low;

        for (int i = 0; i < 12; i++) {
            float quality = (low + high) / 2f;
            byte[] bytes = encodeJpeg(image, quality);
            if (maxBytes == null || bytes.length <= maxBytes) {
                best = quality;
                low = quality;
            } else {
                high = quality;
            }
        }

        if (minBytes != null) {
            for (float quality = best; quality <= 0.92f; quality += 0.02f) {
                byte[] bytes = encodeJpeg(image, quality);
                if ((maxBytes == null || bytes.length <= maxBytes)
                        && bytes.length >= minBytes) {
                    best = quality;
                }
            }
        }

        return best;
    }

    private byte[] encodeJpeg(BufferedImage image, float quality) {
        BufferedImage rgb = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );
        Graphics2D graphics = rgb.createGraphics();
        try {
            graphics.drawImage(image, 0, 0, null);
        } finally {
            graphics.dispose();
        }

        try {
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpeg");
            if (!writers.hasNext()) {
                throw new IllegalStateException("JPEG encoder is unavailable");
            }
            ImageWriter writer = writers.next();
            ImageWriteParam params = writer.getDefaultWriteParam();
            params.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            params.setCompressionQuality(quality);

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try (MemoryCacheImageOutputStream stream =
                         new MemoryCacheImageOutputStream(output)) {
                writer.setOutput(stream);
                writer.write(null, new IIOImage(rgb, null, null), params);
                stream.flush();
            } finally {
                writer.dispose();
            }
            return output.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException("Could not encode JPEG output", exception);
        }
    }

    private byte[] encodePng(BufferedImage image) {
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            if (!ImageIO.write(image, "png", output)) {
                throw new IllegalStateException("PNG encoder is unavailable");
            }
            return output.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException("Could not encode PNG output", exception);
        }
    }

    private String normalizeFormat(String format) {
        String normalized = format == null
                ? "jpeg"
                : format.toLowerCase(Locale.ROOT).replace(".", "");
        if ("jpg".equals(normalized)) normalized = "jpeg";
        if (!"jpeg".equals(normalized) && !"png".equals(normalized)) {
            throw new IllegalArgumentException("Only JPEG and PNG output are supported");
        }
        return normalized;
    }

    public record ProcessedImage(byte[] bytes, String format, String warning) {
    }
}