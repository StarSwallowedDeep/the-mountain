package com.themountain.api.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 이미지 파일 관리 서비스
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class ImageService {

    @Value("${upload.dir:/uploads}")
    private String uploadDir;

    @Transactional
    public void deleteImageFile(String imageUrl) {
        if (imageUrl == null || !imageUrl.startsWith("/uploads/")) return;
        try {
            Path file = Paths.get(uploadDir, imageUrl.substring("/uploads/".length()));
            Files.deleteIfExists(file);
            log.info("[ImageService] 이미지 파일 삭제: {}", file);
        } catch (IOException e) {
            log.warn("[ImageService] 이미지 파일 삭제 실패: {}", e.getMessage());
        }
    }

    public String getUploadDir() {
        return uploadDir;
    }

    /** 업로드 가능한 이미지 MIME 타입(JPG/PNG/WEBP)의 확장자. 지원하지 않으면 null. */
    public String allowedExtension(String contentType) {
        if (contentType == null) return null;
        return switch (contentType.toLowerCase()) {
            case "image/jpeg", "image/jpg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> null;
        };
    }

    /** 업로드 루트 하위 폴더(subDir)에 파일을 저장하고 웹 경로(/uploads/{subDir}/{filename})를 돌려준다. */
    public String saveFile(String subDir, String filename, MultipartFile file) throws IOException {
        Path directory = Paths.get(uploadDir, subDir);
        Files.createDirectories(directory);
        Files.write(directory.resolve(filename), file.getBytes());
        return "/uploads/" + subDir + "/" + filename;
    }
}
