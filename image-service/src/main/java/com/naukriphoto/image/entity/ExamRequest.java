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
@Table(name = "exam_requests")
public class ExamRequest {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String examName;

    private String email;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
