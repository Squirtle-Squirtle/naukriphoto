package com.naukriphoto.conversionservice.service;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.assertThat;

class ImageProcessingServiceTest {

    private final ImageProcessingService service = new ImageProcessingService();

    @Test
    void producesExactDimensionsAndJpegWithinMaximumSize() throws Exception {
        BufferedImage source = gradientImage(800, 400);

        ImageProcessingService.ProcessedImage result =
                service.process(source, 200, 230, "jpeg", 10, 50);

        BufferedImage decoded =
                ImageIO.read(new ByteArrayInputStream(result.bytes()));

        assertThat(decoded.getWidth()).isEqualTo(200);
        assertThat(decoded.getHeight()).isEqualTo(230);
        assertThat(result.format()).isEqualTo("jpeg");
        assertThat(result.bytes().length).isLessThanOrEqualTo(50 * 1024);
    }

    @Test
    void convertsToPng() throws Exception {
        BufferedImage source = gradientImage(300, 300);

        ImageProcessingService.ProcessedImage result =
                service.process(source, 120, 120, "png", null, null);

        BufferedImage decoded =
                ImageIO.read(new ByteArrayInputStream(result.bytes()));

        assertThat(decoded.getWidth()).isEqualTo(120);
        assertThat(decoded.getHeight()).isEqualTo(120);
        assertThat(result.format()).isEqualTo("png");
    }

    private BufferedImage gradientImage(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        for (int x = 0; x < width; x++) {
            graphics.setColor(new Color(x * 255 / width, 100, 180));
            graphics.fillRect(x, 0, 1, height);
        }
        graphics.dispose();
        return image;
    }
}
