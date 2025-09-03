package com.example.newsaggregator.service;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

public interface FileStorageService {
    String saveFile(MultipartFile file);
    void deleteFile(String filename);
    Path load(String filename);
}
