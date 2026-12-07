package com.themountain.api.controller;

import com.themountain.api.auth.JwtAuthHelper;
import com.themountain.api.dto.groupware.FactApprovalActionRequest;
import com.themountain.api.dto.groupware.FactApprovalAttachmentResponse;
import com.themountain.api.dto.groupware.FactApprovalDetailResponse;
import com.themountain.api.dto.groupware.FactApprovalRequest;
import com.themountain.api.dto.groupware.FactApprovalResponse;
import com.themountain.api.service.ApprovalAttachmentService;
import com.themountain.api.service.GroupwareApprovalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** 어드민 전자결재 API. 모든 요청은 로그인한 직원 기준으로 처리한다. */
@RestController
@RequestMapping("/api/admin/groupware/approvals")
@RequiredArgsConstructor
public class AdminGroupwareController {
    private final GroupwareApprovalService approvalService;
    private final ApprovalAttachmentService attachmentService;
    private final JwtAuthHelper jwtAuthHelper;

    @GetMapping
    public Page<FactApprovalResponse> list(
            @RequestParam(defaultValue = "mine-inbox") String scope,
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PageableDefault(size = 20, sort = {"createdAt", "approvalId"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return approvalService.list(scope, jwtAuthHelper.requireEmployeeId(authHeader), keyword, status, from, to, pageable);
    }

    @GetMapping("/{id}")
    public FactApprovalDetailResponse get(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return approvalService.get(id, jwtAuthHelper.requireEmployeeId(authHeader));
    }

    @PostMapping
    public FactApprovalDetailResponse create(@Valid @RequestBody FactApprovalRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return approvalService.create(request, jwtAuthHelper.requireEmployeeId(authHeader));
    }

    @PutMapping("/{id}")
    public FactApprovalDetailResponse update(@PathVariable Long id, @Valid @RequestBody FactApprovalRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return approvalService.update(id, request, jwtAuthHelper.requireEmployeeId(authHeader));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        approvalService.delete(id, jwtAuthHelper.requireEmployeeId(authHeader));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/submit")
    public FactApprovalDetailResponse submit(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return approvalService.submit(id, jwtAuthHelper.requireEmployeeId(authHeader));
    }

    @PostMapping("/{id}/cancel")
    public FactApprovalDetailResponse cancel(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return approvalService.cancel(id, jwtAuthHelper.requireEmployeeId(authHeader));
    }

    @PostMapping("/{id}/lines/{lineId}/approve")
    public FactApprovalDetailResponse approve(@PathVariable Long id, @PathVariable Long lineId,
            @Valid @RequestBody(required = false) FactApprovalActionRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return approvalService.approve(id, lineId, jwtAuthHelper.requireEmployeeId(authHeader),
                request == null ? null : request.getComment());
    }

    @PostMapping("/{id}/lines/{lineId}/reject")
    public FactApprovalDetailResponse reject(@PathVariable Long id, @PathVariable Long lineId,
            @Valid @RequestBody(required = false) FactApprovalActionRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return approvalService.reject(id, lineId, jwtAuthHelper.requireEmployeeId(authHeader),
                request == null ? null : request.getComment());
    }

    @PostMapping(value = "/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FactApprovalAttachmentResponse addAttachment(@PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return attachmentService.add(id, jwtAuthHelper.requireEmployeeId(authHeader), file);
    }

    @DeleteMapping("/{id}/attachments/{attachId}")
    public ResponseEntity<Void> removeAttachment(@PathVariable Long id, @PathVariable Long attachId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        attachmentService.remove(id, attachId, jwtAuthHelper.requireEmployeeId(authHeader));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/attachments/{attachId}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id, @PathVariable Long attachId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        ApprovalAttachmentService.Download file =
                attachmentService.download(id, attachId, jwtAuthHelper.requireEmployeeId(authHeader));
        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
        if (file.contentType() != null) {
            try {
                mediaType = MediaType.parseMediaType(file.contentType());
            } catch (RuntimeException ignore) {
                // 알 수 없는 형식은 octet-stream 으로 내려준다
            }
        }
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.originalName(), StandardCharsets.UTF_8).build().toString())
                .body(file.resource());
    }
}
