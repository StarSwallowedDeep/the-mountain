package com.themountain.api.service;

import com.themountain.api.dto.finance.FactJournalEntryRequest;
import com.themountain.api.dto.finance.FactJournalEntryResponse;
import com.themountain.api.entity.FactJournal;
import com.themountain.api.entity.FactJournalEntry;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactJournalEntryRepository;
import com.themountain.api.repository.FactJournalRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FactJournalEntry의 조회·등록·삭제와 DTO 변환을 담당한다. 확정된 전표의 분개는 바꿀 수 없다. */
@Service
public class FactJournalEntryService extends AbstractJpaDtoCrudService<FactJournalEntry, Long, FactJournalEntryRequest, FactJournalEntryResponse> {
    private final MasterReferences refs;
    private final FactJournalRepository journalRepository;

    public FactJournalEntryService(FactJournalEntryRepository repository, MasterReferences refs, FactJournalRepository journalRepository) {
        super(repository, FactJournalEntryRequest::toEntity, FactJournalEntryResponse::from);
        this.refs = refs;
        this.journalRepository = journalRepository;
    }

    @Override
    protected void validate(FactJournalEntryRequest request) {
        if (request.getJournalId() != null) {
            // 확정 API 와 동시에 들어와도 순서가 갈리도록 전표를 먼저 잠근 뒤 상태를 검사한다.
            FactJournal journal = journalRepository.findByIdForUpdate(request.getJournalId())
                    .orElseThrow(() -> BusinessRuleException.badRequest("선택한 전표를 찾을 수 없습니다."));
            requireDraft(journal);
        }
        refs.account(request.getAccountId());
        // 전표 단위 차변·대변 합계 균형은 전표 확정 시점에 검증한다.
        boolean debitNegative = request.getDebitAmount().signum() < 0;
        boolean creditNegative = request.getCreditAmount().signum() < 0;
        if (debitNegative || creditNegative) {
            throw BusinessRuleException.badRequest("차변·대변 금액은 음수일 수 없습니다.");
        }
        boolean hasDebit = request.getDebitAmount().signum() > 0;
        boolean hasCredit = request.getCreditAmount().signum() > 0;
        if (!hasDebit && !hasCredit) {
            throw BusinessRuleException.badRequest("금액을 입력하세요. 한 줄에는 차변 또는 대변 중 하나만 입력합니다.");
        }
        if (hasDebit && hasCredit) {
            throw BusinessRuleException.badRequest("한 줄에는 차변 또는 대변 중 하나만 입력하세요. 차변·대변 합계는 전표 확정 시 맞춥니다.");
        }
    }

    @Transactional
    @Override
    public void deleteById(Long id) {
        findById(id).ifPresent(entry ->
                journalRepository.findByIdForUpdate(entry.getJournalId()).ifPresent(FactJournalEntryService::requireDraft));
        super.deleteById(id);
    }

    private static void requireDraft(FactJournal journal) {
        if (!"작성중".equals(journal.getStatus())) {
            throw BusinessRuleException.badRequest("확정된 전표의 분개는 바꿀 수 없습니다.");
        }
    }
}