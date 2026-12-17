package com.naukriphoto.image.service;

import com.naukriphoto.image.entity.Image;
import com.naukriphoto.image.repository.ImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UploadCleanupService {

    private final ImageRepository imageRepository;
    private final StorageService storageService;

    @Value("${cleanup.retention-minutes:30}")
    private long retentionMinutes;

    @Scheduled(fixedDelayString = "${cleanup.interval-ms:300000}")
    public void deleteExpiredUploads() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(retentionMinutes);
        List<Image> expired = imageRepository.findByCreatedAtBefore(cutoff);
        for (Image image : expired) {
            storageService.delete(image.getFileName());
            imageRepository.delete(image);
        }
    }
}
