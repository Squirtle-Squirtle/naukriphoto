package com.naukriphoto.image.service;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    String store(MultipartFile file, String fileName);

    void delete(String fileName);
}