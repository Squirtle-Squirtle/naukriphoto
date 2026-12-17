package com.naukriphoto.image.repository;

import com.naukriphoto.image.entity.Image;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ImageRepository extends JpaRepository<Image, UUID> {
    List<Image> findByCreatedAtBefore(LocalDateTime cutoff);
}