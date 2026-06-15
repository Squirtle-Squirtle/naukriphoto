package com.naukriphoto.image.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "images")
public class Image {

    @Id
    private UUID id;

    private String originalName;

    private String fileName;

    private String contentType;

    private Long size;

    private String url;

    private LocalDateTime createdAt;
}