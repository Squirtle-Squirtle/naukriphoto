package com.naukriphoto.image.service;

import com.naukriphoto.image.dto.ImageMetadataResponse;
import com.naukriphoto.image.dto.UploadResponse;
import com.naukriphoto.image.entity.Image;
import com.naukriphoto.image.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ImageService {

    private final ImageRepository imageRepository;
    private final StorageService storageService;

    public UploadResponse upload(MultipartFile file) {

        try {
            UUID imageId = UUID.randomUUID();

            String fileName = imageId + "_" + file.getOriginalFilename();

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

            imageRepository.save(image);

            // 4. response
            return UploadResponse.builder()
                    .imageId(imageId.toString())
                    .url(url)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Upload failed", e);
        }
    }

    public ImageMetadataResponse getMetadata(String id) {

        Image image = imageRepository.findById(UUID.fromString(id))
                .orElseThrow(() -> new RuntimeException("Image not found"));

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