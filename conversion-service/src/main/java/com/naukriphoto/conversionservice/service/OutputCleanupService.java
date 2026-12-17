package com.naukriphoto.conversionservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;

@Service
@Slf4j
public class OutputCleanupService {

    @Value("${cleanup.retention-minutes:30}")
    private long retentionMinutes;

    @Scheduled(fixedDelayString = "${cleanup.interval-ms:300000}")
    public void deleteExpiredOutputs() {
        Path directory = Path.of("uploads");
        if (!Files.isDirectory(directory)) return;

        Instant cutoff = Instant.now().minusSeconds(retentionMinutes * 60);
        try (var files = Files.list(directory)) {
            files.filter(Files::isRegularFile).forEach(file -> {
                try {
                    FileTime modified = Files.getLastModifiedTime(file);
                    if (modified.toInstant().isBefore(cutoff)) {
                        Files.deleteIfExists(file);
                    }
                } catch (IOException exception) {
                    log.warn("Could not inspect or delete expired output {}", file, exception);
                }
            });
        } catch (IOException exception) {
            log.warn("Could not scan conversion output directory", exception);
        }
    }
}
