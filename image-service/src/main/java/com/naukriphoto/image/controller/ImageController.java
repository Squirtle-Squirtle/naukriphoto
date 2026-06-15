package com.naukriphoto.image.controller;

import com.naukriphoto.common.response.ApiResponse;
import com.naukriphoto.image.dto.ImageMetadataResponse;
import com.naukriphoto.image.dto.UploadResponse;
import com.naukriphoto.image.service.ImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @PostMapping("/upload")
    public ApiResponse<UploadResponse> upload(
            @RequestParam("file") MultipartFile file) {

        return ApiResponse.<UploadResponse>builder()
                .success(true)
                .message("Image uploaded successfully")
                .data(imageService.upload(file))
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<ImageMetadataResponse> getById(@PathVariable("id") String id) {

        return ApiResponse.<ImageMetadataResponse>builder()
                .success(true)
                .message("Image metadata fetched successfully")
                .data(imageService.getMetadata(id))
                .build();
    }
}