package com.naukriphoto.image.repository;

import com.naukriphoto.image.entity.ExamRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ExamRequestRepository extends JpaRepository<ExamRequest, UUID> {
}
