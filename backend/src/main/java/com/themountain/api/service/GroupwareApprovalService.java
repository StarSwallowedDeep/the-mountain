package com.themountain.api.service;

import com.themountain.api.dto.groupware.FactApprovalDetailResponse;
import com.themountain.api.dto.groupware.FactApprovalAttachmentResponse;
import com.themountain.api.dto.groupware.FactApprovalLineResponse;
import com.themountain.api.dto.groupware.FactApprovalRequest;
import com.themountain.api.dto.groupware.FactApprovalResponse;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.FactApproval;
import com.themountain.api.entity.FactApprovalAttachment;
import com.themountain.api.entity.FactApprovalLine;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.FactApprovalAttachmentRepository;
import com.themountain.api.repository.FactApprovalLineRepository;
import com.themountain.api.repository.FactApprovalRepository;
import com.themountain.api.service.support.MasterNames;
import com.themountain.api.service.support.ResponseNames;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 전자결재: 문서(기안·수정·삭제·상신·취소)와 결재선 승인·반려. 상태 변경은 문서 행을 먼저 잠근 뒤 검사한다. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GroupwareApprovalService {
    private static final int MAX_LINES = 5;

    private final FactApprovalRepository repository;
    private final FactApprovalLineRepository lineRepository;
    private final FactApprovalAttachmentRepository attachmentRepository;
    private final DimEmployeeRepository employeeRepository;
    private final MasterCodeSequenceService sequenceService;
    private final FileAttachmentService fileService;
    private final MasterNames names;

    // ---------- 조회 ----------

    /** keyword·status 는 비어 있으면 쓰지 않고, 기간은 등록일 기준(시작일 0시 이상, 종료일 다음날 0시 미만)이다. */
    public Page<FactApprovalResponse> list(String scope, String me, String keyword, String status,
            LocalDate from, LocalDate to, Pageable pageable) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        String st = status == null ? "" : status.trim();
        LocalDateTime fromAt = from == null ? LocalDateTime.of(1970, 1, 1, 0, 0) : from.atStartOfDay();
        LocalDateTime toAt = to == null ? LocalDateTime.of(2999, 12, 31, 0, 0) : to.plusDays(1).atStartOfDay();
        Page<FactApproval> page;
        switch (scope == null ? "mine-inbox" : scope) {
            case "all" -> {
                if (!isPrivileged()) throw BusinessRuleException.forbidden("전체 결재 문서를 볼 권한이 없습니다.");
                page = repository.searchAll(q, st, fromAt, toAt, pageable);
            }
            case "mine-inbox" -> page = repository.findInbox(me, q, st, fromAt, toAt, pageable);
            case "mine-drafts" -> page = repository.searchByRequester(me, q, st, fromAt, toAt, pageable);
            default -> throw BusinessRuleException.badRequest("조회 범위가 올바르지 않습니다.");
        }
        Page<FactApprovalResponse> result = page.map(FactApprovalResponse::from);
        fillCurrentStep(result.getContent());
        return ResponseNames.fillPage(result);
    }

    public FactApprovalDetailResponse get(Long id, String me) {
        FactApproval doc = findDoc(id);
        assertCanView(doc, me);
        return toDetail(doc, me);
    }

    /** 기안자·결재선 직원·SUPER_ADMIN/MANAGER 만 열람할 수 있다. */
    public void assertCanView(FactApproval doc, String me) {
        if (me.equals(doc.getRequesterId()) || isPrivileged()
                || lineRepository.existsByApprovalIdAndApproverId(doc.getApprovalId(), me)) {
            return;
        }
        throw BusinessRuleException.forbidden("이 결재 문서를 볼 권한이 없습니다.");
    }

    // ---------- 기안·수정·삭제 ----------

    @Transactional
    public FactApprovalDetailResponse create(FactApprovalRequest request, String me) {
        DimEmployee requester = employeeRepository.findById(me)
                .orElseThrow(() -> BusinessRuleException.badRequest("기안자 직원 정보를 찾을 수 없습니다."));
        List<String> approverIds = validateLines(request.getLines(), me);

        FactApproval doc = new FactApproval();
        doc.setDocNo(sequenceService.nextDateCode("APR", LocalDate.now()));
        doc.setTitle(request.getTitle().trim());
        doc.setContent(request.getContent());
        doc.setApprovalType(request.getApprovalType().trim());
        doc.setRequesterId(me);
        doc.setOrgId(requester.getOrgId());
        doc.setStatus("기안");
        doc = repository.save(doc);
        insertLines(doc.getApprovalId(), approverIds);
        log.info("[Approval] 기안 approvalId={} steps={}", doc.getApprovalId(), approverIds.size());
        return toDetail(doc, me);
    }

    @Transactional
    public FactApprovalDetailResponse update(Long id, FactApprovalRequest request, String me) {
        FactApproval doc = lockDraftOfRequester(id, me, "수정");
        List<String> approverIds = validateLines(request.getLines(), me);
        doc.setTitle(request.getTitle().trim());
        doc.setContent(request.getContent());
        doc.setApprovalType(request.getApprovalType().trim());
        repository.save(doc);
        lineRepository.deleteAllByApprovalId(id);
        insertLines(id, approverIds);
        log.info("[Approval] 기안 수정 approvalId={} steps={}", id, approverIds.size());
        return toDetail(doc, me);
    }

    @Transactional
    public void delete(Long id, String me) {
        FactApproval doc = lockDraftOfRequester(id, me, "삭제");
        List<FactApprovalAttachment> attachments = attachmentRepository.findByApprovalIdOrderByAttachIdAsc(id);
        attachmentRepository.deleteAll(attachments);
        lineRepository.deleteAllByApprovalId(id);
        repository.delete(doc);
        for (FactApprovalAttachment attachment : attachments) {
            fileService.deleteAfterCommit(ApprovalAttachmentService.SUB_DIR, attachment.getStoredName());
        }
        log.info("[Approval] 기안 삭제 approvalId={} attachments={}", id, attachments.size());
    }

    // ---------- 상신·취소 ----------

    @Transactional
    public FactApprovalDetailResponse submit(Long id, String me) {
        FactApproval doc = lockDraftOfRequester(id, me, "상신");
        List<FactApprovalLine> lines = lineRepository.findByApprovalIdOrderByStepNoAsc(id);
        if (lines.isEmpty()) {
            throw BusinessRuleException.badRequest("결재선을 1명 이상 지정해야 상신할 수 있습니다.");
        }
        doc.setStatus("상신");
        doc.setRequestedDate(LocalDateTime.now());
        doc.setCompletedDate(null);
        repository.save(doc);
        log.info("[Approval] 상신 approvalId={} steps={}", id, lines.size());
        return toDetail(doc, me);
    }

    @Transactional
    public FactApprovalDetailResponse cancel(Long id, String me) {
        FactApproval doc = lockDoc(id);
        if (!me.equals(doc.getRequesterId())) {
            throw BusinessRuleException.forbidden("기안자 본인만 상신을 취소할 수 있습니다.");
        }
        if (!"상신".equals(doc.getStatus())) {
            throw BusinessRuleException.badRequest("상신 상태의 문서만 취소할 수 있습니다.");
        }
        List<FactApprovalLine> lines = lineRepository.findByApprovalIdOrderByStepNoAsc(id);
        if (lines.stream().anyMatch(l -> !"대기".equals(l.getStatus()))) {
            throw BusinessRuleException.badRequest("이미 결재가 진행되어 취소할 수 없습니다.");
        }
        doc.setStatus("취소");
        doc.setCompletedDate(LocalDateTime.now());
        repository.save(doc);
        log.info("[Approval] 상신 취소 approvalId={}", id);
        return toDetail(doc, me);
    }

    // ---------- 결재 ----------

    @Transactional
    public FactApprovalDetailResponse approve(Long id, Long lineId, String me, String comment) {
        return decide(id, lineId, me, comment, true);
    }

    @Transactional
    public FactApprovalDetailResponse reject(Long id, Long lineId, String me, String comment) {
        return decide(id, lineId, me, comment, false);
    }

    private FactApprovalDetailResponse decide(Long id, Long lineId, String me, String comment, boolean approve) {
        FactApproval doc = lockDoc(id);
        FactApprovalLine line = lineRepository.findById(lineId)
                .filter(l -> id.equals(l.getApprovalId()))
                .orElseThrow(() -> BusinessRuleException.notFound("결재선을 찾을 수 없습니다."));
        if (!me.equals(line.getApproverId())) {
            throw BusinessRuleException.forbidden("지정된 결재자만 처리할 수 있습니다.");
        }
        if (!"상신".equals(doc.getStatus())) {
            throw BusinessRuleException.badRequest("상신 상태의 문서만 결재할 수 있습니다.");
        }
        if (!"대기".equals(line.getStatus())) {
            throw BusinessRuleException.badRequest("이미 처리된 결재입니다.");
        }
        List<FactApprovalLine> lines = lineRepository.findByApprovalIdOrderByStepNoAsc(id);
        boolean myTurn = lines.stream()
                .filter(l -> l.getStepNo() < line.getStepNo())
                .allMatch(l -> "승인".equals(l.getStatus()));
        if (!myTurn) {
            throw BusinessRuleException.badRequest("아직 결재 차례가 아닙니다.");
        }
        String trimmed = comment == null ? null : comment.trim();
        if (trimmed != null && trimmed.isEmpty()) trimmed = null;
        if (!approve && trimmed == null) {
            throw BusinessRuleException.badRequest("반려 의견을 입력해주세요.");
        }

        LocalDateTime now = LocalDateTime.now();
        line.setStatus(approve ? "승인" : "반려");
        line.setActedAt(now);
        line.setComment(trimmed);
        lineRepository.save(line);

        boolean lastStep = lines.stream().noneMatch(l -> l.getStepNo() > line.getStepNo());
        if (!approve) {
            doc.setStatus("반려");
            doc.setCompletedDate(now);
        } else if (lastStep) {
            doc.setStatus("승인");
            doc.setCompletedDate(now);
        }
        repository.save(doc);
        log.info("[Approval] 결재 approvalId={} stepNo={} result={} docStatus={}",
                id, line.getStepNo(), line.getStatus(), doc.getStatus());
        return toDetail(doc, me);
    }

    // ---------- 내부 ----------

    private FactApproval findDoc(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> BusinessRuleException.notFound("결재 문서를 찾을 수 없습니다."));
    }

    /** 상태를 검사하기 전에 문서 행을 먼저 잠근다. 다른 행을 잠그는 경우에도 문서가 항상 먼저다. */
    private FactApproval lockDoc(Long id) {
        return repository.findByIdForUpdate(id)
                .orElseThrow(() -> BusinessRuleException.notFound("결재 문서를 찾을 수 없습니다."));
    }

    private FactApproval lockDraftOfRequester(Long id, String me, String action) {
        FactApproval doc = lockDoc(id);
        if (!me.equals(doc.getRequesterId())) {
            throw BusinessRuleException.forbidden("기안자 본인만 " + action + "할 수 있습니다.");
        }
        if (!"기안".equals(doc.getStatus())) {
            throw BusinessRuleException.badRequest("기안 상태의 문서만 " + action + "할 수 있습니다.");
        }
        return doc;
    }

    /** 결재선 1~5단계, 중복·기안자 본인 불가, 존재하는 직원만. 결재자 ID를 순서대로 돌려준다. */
    private List<String> validateLines(List<FactApprovalRequest.Line> lines, String me) {
        List<String> ids = new ArrayList<>();
        if (lines != null) {
            for (FactApprovalRequest.Line line : lines) {
                ids.add(line.getApproverId().trim());
            }
        }
        if (ids.size() > MAX_LINES) {
            throw BusinessRuleException.badRequest("결재선은 최대 5단계까지 지정할 수 있습니다.");
        }
        Set<String> distinct = new LinkedHashSet<>(ids);
        if (distinct.size() != ids.size()) {
            throw BusinessRuleException.badRequest("같은 결재자를 중복해서 지정할 수 없습니다.");
        }
        if (distinct.contains(me)) {
            throw BusinessRuleException.badRequest("기안자 본인은 결재자로 지정할 수 없습니다.");
        }
        if (!distinct.isEmpty()) {
            var approvers = employeeRepository.findAllById(distinct);
            if (approvers.size() != distinct.size()) {
                throw BusinessRuleException.badRequest("선택한 결재자를 찾을 수 없습니다.");
            }
            if (approvers.stream().anyMatch(e -> e.getResignDate() != null && !e.getResignDate().isAfter(LocalDate.now()))) {
                throw BusinessRuleException.badRequest("퇴사한 직원은 결재자로 지정할 수 없습니다.");
            }
        }
        return ids;
    }

    private void insertLines(Long approvalId, List<String> approverIds) {
        List<FactApprovalLine> lines = new ArrayList<>();
        int step = 1;
        for (String approverId : approverIds) {
            FactApprovalLine line = new FactApprovalLine();
            line.setApprovalId(approvalId);
            line.setStepNo(step++);
            line.setApproverId(approverId);
            line.setStatus("대기");
            lines.add(line);
        }
        lineRepository.saveAll(lines);
    }

    private FactApprovalDetailResponse toDetail(FactApproval doc, String me) {
        Long id = doc.getApprovalId();
        List<FactApprovalLine> lines = lineRepository.findByApprovalIdOrderByStepNoAsc(id);
        FactApprovalDetailResponse detail = FactApprovalDetailResponse.from(doc);

        detail.setLines(ResponseNames.fillList(lines.stream().map(FactApprovalLineResponse::from).toList()));
        detail.setAttachments(attachmentRepository.findByApprovalIdOrderByAttachIdAsc(id).stream()
                .map(FactApprovalAttachmentResponse::from).toList());

        boolean requester = me.equals(doc.getRequesterId());
        detail.setCanEdit(requester && "기안".equals(doc.getStatus()));
        detail.setCanCancel(requester && "상신".equals(doc.getStatus())
                && lines.stream().allMatch(l -> "대기".equals(l.getStatus())));
        if ("상신".equals(doc.getStatus())) {
            lines.stream().filter(l -> "대기".equals(l.getStatus())).findFirst()
                    .filter(l -> me.equals(l.getApproverId()))
                    .ifPresent(l -> detail.setMyActionLineId(l.getLineId()));
        }
        return ResponseNames.fillOne(detail);
    }

    /** 목록 행에 결재선 단계 수와 현재 결재 단계·결재자를 채운다(결재선·이름 각각 한 번에 조회). */
    private void fillCurrentStep(List<FactApprovalResponse> rows) {
        if (rows.isEmpty()) return;
        List<Long> ids = rows.stream().map(FactApprovalResponse::getApprovalId).toList();
        Map<Long, List<FactApprovalLine>> byApproval = new HashMap<>();
        for (FactApprovalLine line : lineRepository.findByApprovalIdInOrderByApprovalIdAscStepNoAsc(ids)) {
            byApproval.computeIfAbsent(line.getApprovalId(), k -> new ArrayList<>()).add(line);
        }
        Set<String> approverIds = new LinkedHashSet<>();
        for (FactApprovalResponse row : rows) {
            List<FactApprovalLine> lines = byApproval.getOrDefault(row.getApprovalId(), List.of());
            row.setTotalSteps(lines.size());
            if ("상신".equals(row.getStatus())) {
                lines.stream().filter(l -> "대기".equals(l.getStatus())).findFirst().ifPresent(l -> {
                    row.setCurrentStep(l.getStepNo());
                    row.setCurrentApproverId(l.getApproverId());
                    approverIds.add(l.getApproverId());
                });
            }
        }
        if (approverIds.isEmpty()) return;
        Map<String, String> employeeNames = names.employees(approverIds);
        for (FactApprovalResponse row : rows) {
            if (row.getCurrentApproverId() != null) {
                row.setCurrentApproverName(employeeNames.get(row.getCurrentApproverId()));
            }
        }
    }

    private boolean isPrivileged() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream().anyMatch(a ->
                "ROLE_SUPER_ADMIN".equals(a.getAuthority()) || "ROLE_MANAGER".equals(a.getAuthority()));
    }
}
