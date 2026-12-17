package com.naukriphoto.conversionservice.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImageResizingTestSuiteTest {

    private final ImageProcessingService service = new ImageProcessingService();

    @ParameterizedTest(name = "{0}")
    @MethodSource("resizingCases")
    void convertsVariedDummyPhotos(
            String name,
            int sourceWidth,
            int sourceHeight,
            int sourceType,
            int targetWidth,
            int targetHeight,
            String format,
            Integer maxFileSizeKB
    ) throws Exception {
        BufferedImage source = createSource(sourceWidth, sourceHeight, sourceType);

        ImageProcessingService.ProcessedImage result =
                service.process(
                        source,
                        targetWidth,
                        targetHeight,
                        format,
                        null,
                        maxFileSizeKB
                );

        BufferedImage decoded =
                ImageIO.read(new ByteArrayInputStream(result.bytes()));

        assertThat(decoded).isNotNull();
        assertThat(decoded.getWidth()).isEqualTo(targetWidth);
        assertThat(decoded.getHeight()).isEqualTo(targetHeight);
        assertThat(result.format()).isEqualTo(format);
        if (maxFileSizeKB != null) {
            assertThat(result.bytes().length)
                    .isLessThanOrEqualTo(maxFileSizeKB * 1024);
        }
    }

    @Test
    void rejectsAnImpossibleMaximumFileSizeWithAUsefulMessage() {
        BufferedImage source = createSource(3000, 2000, BufferedImage.TYPE_INT_RGB);

        assertThatThrownBy(() ->
                service.process(source, 200, 200, "jpeg", null, 1)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The requested dimensions cannot meet the maximum file size");
    }

    @Test
    void rejectsMinimumLargerThanMaximum() {
        BufferedImage source = createSource(100, 100, BufferedImage.TYPE_INT_RGB);

        assertThatThrownBy(() ->
                service.process(source, 100, 100, "jpeg", 50, 10)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Minimum file size cannot exceed maximum file size");
    }

    private static Stream<Arguments> resizingCases() {
        return Stream.of(
                Arguments.of(
                        "1x1 source to ultra-wide target",
                        1, 1, BufferedImage.TYPE_INT_RGB,
                        1000, 1, "jpeg", null
                ),
                Arguments.of(
                        "1x1000 source to ultra-wide target",
                        1, 1000, BufferedImage.TYPE_INT_RGB,
                        1000, 1, "jpeg", null
                ),
                Arguments.of(
                        "1000x1 source to ultra-tall target",
                        1000, 1, BufferedImage.TYPE_INT_RGB,
                        1, 1000, "png", null
                ),
                Arguments.of(
                        "small RGB source to exam dimensions",
                        20, 30, BufferedImage.TYPE_INT_RGB,
                        350, 450, "jpeg", 50
                ),
                Arguments.of(
                        "ultra-wide RGB source",
                        5000, 200, BufferedImage.TYPE_INT_RGB,
                        350, 450, "jpeg", 50
                ),
                Arguments.of(
                        "ultra-tall RGB source",
                        200, 5000, BufferedImage.TYPE_INT_RGB,
                        350, 450, "png", null
                ),
                Arguments.of(
                        "landscape RGB source",
                        4000, 3000, BufferedImage.TYPE_INT_RGB,
                        350, 450, "jpeg", 50
                ),
                Arguments.of(
                        "portrait RGB source",
                        3000, 4000, BufferedImage.TYPE_INT_RGB,
                        350, 450, "png", null
                ),
                Arguments.of(
                        "transparent ARGB source",
                        3000, 2000, BufferedImage.TYPE_INT_ARGB,
                        350, 450, "png", null
                ),
                Arguments.of(
                        "grayscale source",
                        2000, 3000, BufferedImage.TYPE_BYTE_GRAY,
                        350, 450, "jpeg", 50
                )
        );
    }

    private BufferedImage createSource(int width, int height, int type) {
        BufferedImage image = new BufferedImage(width, height, type);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setColor(new Color(220, 230, 240));
            graphics.fillRect(0, 0, width, height);
            graphics.setColor(new Color(30, 90, 160));
            graphics.fillRect(0, 0, Math.max(1, width / 2), Math.max(1, height / 2));
            graphics.setColor(new Color(240, 180, 60));
            graphics.fillOval(
                    Math.max(0, width / 4),
                    Math.max(0, height / 4),
                    Math.max(1, width / 2),
                    Math.max(1, height / 2)
            );
        } finally {
            graphics.dispose();
        }
        return image;
    }
}
