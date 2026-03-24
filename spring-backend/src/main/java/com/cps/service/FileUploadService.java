package com.cps.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileUploadService {
    
    @Value("${app.upload.dir}")
    private String uploadDir;
    
    @Value("${app.upload.max-file-size}")
    private long maxFileSize;
    
    @Value("${app.allowed-file-types}")
    private String allowedFileTypes;
    
    /**
     * Upload file
     */
    public String uploadFile(MultipartFile file, String subfolder) throws IOException {
        // Validate file
        validateFile(file);
        
        // Create directory if not exists
        Path uploadPath = Paths.get(uploadDir, subfolder);
        Files.createDirectories(uploadPath);
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        String uniqueFilename = UUID.randomUUID() + "." + fileExtension;
        
        // Save file
        Path filePath = uploadPath.resolve(uniqueFilename);
        Files.write(filePath, file.getBytes());
        
        log.info("File uploaded: {}", filePath);
        
        // Return relative path
        return "/" + uploadDir + "/" + subfolder + "/" + uniqueFilename;
    }
    
    /**
     * Delete file
     */
    public void deleteFile(String fileUrl) throws IOException {
        Path filePath = Paths.get(fileUrl);
        Files.deleteIfExists(filePath);
        log.info("File deleted: {}", filePath);
    }
    
    /**
     * Validate file
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds maximum limit");
        }
        
        String fileExtension = getFileExtension(file.getOriginalFilename());
        if (!allowedFileTypes.contains(fileExtension.toLowerCase())) {
            throw new IllegalArgumentException("File type not allowed");
        }
    }
    
    /**
     * Get file extension
     */
    private String getFileExtension(String filename) {
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
}

// ============= GamificationService =============
