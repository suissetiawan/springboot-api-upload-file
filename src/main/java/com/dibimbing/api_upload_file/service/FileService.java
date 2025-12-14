package com.dibimbing.api_upload_file.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.io.BufferedOutputStream;
import java.io.FileNotFoundException;

@Service
public class FileService {
    @Value("${app.upload-dir}")
    private String uploadDir;

    @PostConstruct
    public void init() throws IOException {
        Path path = Paths.get(uploadDir);
        if (!Files.exists(path)) {
            Files.createDirectories(path);
        }
    }

    public String upload(MultipartFile file) {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename.contains("..")){
            throw new IllegalArgumentException("File name contains invalid path");
        }

        String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
        String savedFilename = UUID.randomUUID().toString() + ext;
        Path path = Paths.get(uploadDir).resolve(savedFilename);

        //buffer copy file
        try (
            
            BufferedInputStream bis = new BufferedInputStream(file.getInputStream());
            BufferedOutputStream bos = new BufferedOutputStream(Files.newOutputStream(path));
        ) {
            bis.transferTo(bos);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file", e);
        }

        return savedFilename;
    }

    public byte[] download(String filename) throws IOException {
        if (filename.contains("..")){
            throw new IllegalArgumentException("File name contains invalid path");
        }

        Path path = Paths.get(uploadDir).resolve(filename);
        
        if (!Files.exists(path)) {
            throw new FileNotFoundException("File not found");
        }

        return Files.readAllBytes(path);
    }

}
