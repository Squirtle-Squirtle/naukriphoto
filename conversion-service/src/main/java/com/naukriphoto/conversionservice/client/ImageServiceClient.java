package com.naukriphoto.conversionservice.client;

import com.naukriphoto.conversionservice.dto.ApiResponse;
import com.naukriphoto.conversionservice.dto.ImageMetadataResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class ImageServiceClient {

    private final RestTemplate restTemplate;

    @Value("${image-service.base-url}")
    private String imageServiceBaseUrl;

    public ImageMetadataResponse getImageMetadata(String imageId) {

        String url = imageServiceBaseUrl + "/api/images/" + imageId;

        ApiResponse<ImageMetadataResponse> response = restTemplate.exchange(
                url,
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<ApiResponse<ImageMetadataResponse>>() {}
        ).getBody();

        if (response == null || response.getData() == null) {
            throw new RuntimeException("Image not found: " + imageId);
        }

        return response.getData();
    }
}