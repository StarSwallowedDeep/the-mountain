package com.themountain.api.service;

import com.themountain.api.dto.groupware.FactApprovalAttachmentResponse;
import com.themountain.api.entity.FactApproval;
import com.themountain.api.entity.FactApprovalAttachment;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactApprovalAttachmentRepository;
import com.themountain.api.repository.FactApprovalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/** 결재 문서 첨부파일 추가·삭제(기안 상태, 기안자만)와 다운로드(열람 권한자). */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApprovalAttachmentService {
    public static final String SUB_DIR = "approvals";
    private static final int MAX_ATTACHMENTS = 5;

    private final FactApprovalRepository approvalRepository;
    private final FactApprovalAttachmentRepository attachmentRepository;
    private final GroupwareApprovalService approvalService;
    private final FileAttachmentService fileService;

    public record Download(Resource resource, String originalName, String contentType) {}

    @Transactional
    public FactApprovalAttachmentResponse add(Long approvalId, String me, MultipartFile file) {
        lockDraftOfRequester(approvalId, me);
        if (attachmentRepository.countByApprovalId(approvalId) >= MAX_ATTACHMENTS) {
            throw BusinessRuleException.badRequest("첨부 파일은 문서당 최대 5개까지 등록할 수 있습니다.");
        }
        FileAttachmentService.StoredFile stored = fileService.save(SUB_DIR, file);
        try {
            FactApprovalAttachment attachment = new FactApprovalAttachment();
            attachment.setApprovalId(approvalId);
            attachment.setOriginalName(stored.originalName());
            attachment.setStoredName(stored.storedName());
            attachment.setFileSize(stored.size());
            attachment.setContentType(stored.contentType());
            attachment = attachmentRepository.saveAndFlush(attachment);
            log.info("[Approval] 첨부 추가 approvalId={} attachId={} size={}",
                    approvalId, attachment.getAttachId(), stored.size());
            return FactApprovalAttachmentResponse.from(attachment);
        } catch (RuntimeException e) {
            fileService.deleteNow(SUB_DIR, stored.storedName());
            throw e;
        }
    }

    @Transactional
    public void remove(Long approvalId, Long attachId, String me) {
        lockDraftOfRequester(approvalId, me);
        FactApprovalAttachment attachment = findAttachment(approvalId, attachId);
        attachmentRepository.delete(attachment);
        fileService.deleteAfterCommit(SUB_DIR, attachment.getStoredName());
        log.info("[Approval] 첨부 삭제 approvalId={} attachId={}", approvalId, attachId);
    }

    public Download download(Long approvalId, Long attachId, String me) {
        FactApproval doc = approvalRepository.findById(approvalId)
                .orElseThrow(() -> BusinessRuleException.notFound("결재 문서를 찾을 수 없습니다."));
        approvalService.assertCanView(doc, me);
        FactApprovalAttachment attachment = findAttachment(approvalId, attachId);
        return new Download(fileService.load(SUB_DIR, attachment.getStoredName()),
                attachment.getOriginalName(), attachment.getContentType());
    }

    private FactApprovalAttachment findAttachment(Long approvalId, Long attachId) {
        return attachmentRepository.findById(attachId)
                .filter(a -> approvalId.equals(a.getApprovalId()))
                .orElseThrow(() -> BusinessRuleException.notFound("첨부 파일을 찾을 수 없습니다."));
    }

    private void lockDraftOfRequester(Long approvalId, String me) {
        FactApproval doc = approvalRepository.findByIdForUpdate(approvalId)
                .orElseThrow(() -> BusinessRuleException.notFound("결재 문서를 찾을 수 없습니다."));
        if (!me.equals(doc.getRequesterId())) {
            throw BusinessRuleException.forbidden("기안자 본인만 첨부 파일을 변경할 수 있습니다.");
        }
        if (!"기안".equals(doc.getStatus())) {
            throw BusinessRuleException.badRequest("기안 상태의 문서만 첨부 파일을 변경할 수 있습니다.");
        }
    }
}
