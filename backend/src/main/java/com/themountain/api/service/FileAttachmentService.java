package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** 일반 문서 첨부 파일 저장·삭제·조회. 이미지 전용 ImageService 의 저장 경로 설정만 재사용한다. */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileAttachmentService {

    public static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "hwp", "hwpx", "txt",
            "jpg", "jpeg", "png", "zip");

    private final ImageService imageService;

    public record StoredFile(String originalName, String storedName, long size, String contentType) {}

    /** 검증 후 /uploads/{subDir}/{UUID}.{ext} 로 저장한다. 저장명은 서버가 만들고 원본명은 표시용으로만 돌려준다. */
    public StoredFile save(String subDir, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw BusinessRuleException.badRequest("첨부할 파일을 선택해주세요.");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw BusinessRuleException.badRequest("파일 크기는 10MB 이하여야 합니다.");
        }
        String originalName = sanitizeName(file.getOriginalFilename());
        int dot = originalName.lastIndexOf('.');
        String ext = dot >= 0 ? originalName.substring(dot + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw BusinessRuleException.badRequest(
                    "허용되지 않는 파일 형식입니다. (pdf, doc, docx, xls, xlsx, ppt, pptx, hwp, hwpx, txt, jpg, jpeg, png, zip)");
        }
        String storedName = UUID.randomUUID() + "." + ext;
        try {
            imageService.saveFile(subDir, storedName, file);
        } catch (IOException e) {
            throw new BusinessRuleException(HttpStatus.INTERNAL_SERVER_ERROR, "파일 저장에 실패했습니다.", e);
        }
        String contentType = file.getContentType();
        if (contentType != null && contentType.length() > 100) contentType = null;
        return new StoredFile(originalName, storedName, file.getSize(), contentType);
    }

    /** 저장된 파일을 즉시 지운다(저장 실패 보상용). */
    public void deleteNow(String subDir, String storedName) {
        try {
            Path file = resolve(subDir, storedName);
            Files.deleteIfExists(file);
        } catch (IOException | RuntimeException e) {
            log.warn("[FileAttachment] 파일 삭제 실패: {}", e.getMessage());
        }
    }

    /** DB 변경이 커밋된 뒤에 파일을 지운다. 트랜잭션이 없으면 바로 지운다. */
    public void deleteAfterCommit(String subDir, String storedName) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    deleteNow(subDir, storedName);
                }
            });
        } else {
            deleteNow(subDir, storedName);
        }
    }

    public Resource load(String subDir, String storedName) {
        Path file = resolve(subDir, storedName);
        if (!Files.isRegularFile(file)) {
            throw BusinessRuleException.notFound("첨부 파일을 찾을 수 없습니다.");
        }
        return new PathResource(file);
    }

    private Path resolve(String subDir, String storedName) {
        Path base = Paths.get(imageService.getUploadDir(), subDir).toAbsolutePath().normalize();
        Path file = base.resolve(storedName).normalize();
        if (!file.startsWith(base)) {
            throw BusinessRuleException.badRequest("잘못된 파일 경로입니다.");
        }
        return file;
    }

    /** 경로 구분자 뒤 이름만 남기고 제어문자·특수문자를 제거한다. 표시용 이름이며 저장 경로에는 쓰지 않는다. */
    private String sanitizeName(String name) {
        String value = name == null ? "" : name;
        int slash = Math.max(value.lastIndexOf('/'), value.lastIndexOf('\\'));
        if (slash >= 0) value = value.substring(slash + 1);
        value = value.replaceAll("[\\p{Cntrl}<>:\"|?*]", "").trim();
        if (value.length() > 200) {
            int dot = value.lastIndexOf('.');
            String ext = dot >= 0 && value.length() - dot <= 10 ? value.substring(dot) : "";
            value = value.substring(0, 200 - ext.length()) + ext;
        }
        return value;
    }
}
