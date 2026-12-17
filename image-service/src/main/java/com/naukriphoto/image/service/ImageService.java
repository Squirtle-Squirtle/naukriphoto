package com.naukriphoto.image.service;

import com.naukriphoto.image.dto.ImageMetadataResponse;
import com.naukriphoto.image.dto.UploadResponse;
import com.naukriphoto.image.entity.Image;
import com.naukriphoto.image.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageService {

    private static final long MAX_UPLOAD_BYTES = 10 * 1024 * 1024;

    private final ImageRepository imageRepository;
    private final StorageService storageService;

    public UploadResponse upload(MultipartFile file) {

        try {
            validateImage(file);
            UUID imageId = UUID.randomUUID();

            String safeOriginalName = sanitizeFileName(file.getOriginalFilename());
            String fileName = imageId + "_" + safeOriginalName;

            // 1. store file
            storageService.store(file, fileName);

            // 2. build URL
            String url = "http://localhost:8081/files/" + fileName;

            // 3. save metadata
            Image image = Image.builder()
                    .id(imageId)
                    .originalName(file.getOriginalFilename())
                    .fileName(fileName)
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .url(url)
                    .createdAt(LocalDateTime.now())
                    .build();

            imageRepository.save(Objects.requireNonNull(image));

            // 4. response
            return UploadResponse.builder()
                    .imageId(imageId.toString())
                    .url(url)
                    .build();

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Upload failed", e);
        }
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a non-empty image");
        }
        if (file.getSize() > MAX_UPLOAD_BYTES) {
            throw new IllegalArgumentException("Image exceeds the 10 MB upload limit");
        }

        byte[] bytes = getBytes(file);
        try {
            if (ImageIO.read(new ByteArrayInputStream(bytes)) == null) {
                throw new IllegalArgumentException("The file is not a readable image");
            }
        } catch (Exception exception) {
            throw new IllegalArgumentException("The file is not a readable image", exception);
        }
    }

    private byte[] getBytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (Exception exception) {
            throw new IllegalArgumentException("Could not read the uploaded image", exception);
        }
    }

    private String sanitizeFileName(String originalName) {
        String name = originalName == null ? "image" : originalName;
        String fileName = Path.of(name).getFileName().toString();
        String safeName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        return safeName.isBlank() ? "image" : safeName;
    }

    public ImageMetadataResponse getMetadata(String id) {

        Image image = imageRepository.findById(
                        Objects.requireNonNull(UUID.fromString(id)))
                .orElseThrow(() -> new ImageNotFoundException("Image not found"));

        return ImageMetadataResponse.builder()
                .id(image.getId().toString())
                .originalName(image.getOriginalName())
                .fileName(image.getFileName())
                .contentType(image.getContentType())
                .size(image.getSize())
                .url(image.getUrl())
                .build();
    }
}