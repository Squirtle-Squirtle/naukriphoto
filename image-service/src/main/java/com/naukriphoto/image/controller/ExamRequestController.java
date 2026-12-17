package com.naukriphoto.image.controller;

import com.naukriphoto.common.response.ApiResponse;
import com.naukriphoto.image.dto.ExamRequestPayload;
import com.naukriphoto.image.service.ExamRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exam-requests")
@RequiredArgsConstructor
public class ExamRequestController {

    private final ExamRequestService examRequestService;

    @PostMapping
    public ApiResponse<Void> create(@RequestBody ExamRequestPayload payload) {
        examRequestService.create(payload);
        return ApiResponse.<Void>builder()
                .success(true)
                .message("Exam request received")
                .build();
    }
}
