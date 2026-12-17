package com.naukriphoto.image.service;

import com.naukriphoto.image.dto.ExamRequestPayload;
import com.naukriphoto.image.entity.ExamRequest;
import com.naukriphoto.image.repository.ExamRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExamRequestService {

    private final ExamRequestRepository examRequestRepository;

    public void create(ExamRequestPayload payload) {
        if (payload == null || payload.getExamName() == null
                || payload.getExamName().isBlank()) {
            throw new IllegalArgumentException("Please enter the exam name");
        }

        String examName = payload.getExamName().trim();
        if (examName.length() > 120) {
            throw new IllegalArgumentException("Exam name is too long");
        }

        String email = payload.getEmail() == null
                ? null
                : payload.getEmail().trim();
        if (email != null && email.length() > 254) {
            throw new IllegalArgumentException("Email address is too long");
        }

        examRequestRepository.save(ExamRequest.builder()
                .id(UUID.randomUUID())
                .examName(examName)
                .email(email)
                .createdAt(LocalDateTime.now())
                .build());
    }
}
