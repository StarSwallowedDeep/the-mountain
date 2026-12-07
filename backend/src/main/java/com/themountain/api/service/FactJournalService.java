package com.themountain.api.service;

import com.themountain.api.dto.finance.FactJournalRequest;
import com.themountain.api.dto.finance.FactJournalResponse;
import com.themountain.api.entity.FactJournal;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactJournalEntryRepository;
import com.themountain.api.repository.FactJournalRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ResponseNames;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 전표 조회·등록·삭제·확정과 전표 번호 생성 규칙을 담당한다. */
@Slf4j
@Service
public class FactJournalService extends AbstractJpaDtoCrudService<FactJournal, String, FactJournalRequest, FactJournalResponse> {
    private final FactJournalRepository repository;
    private final FactJournalEntryRepository entryRepository;
    private final MasterCodeSequenceService codeSequenceService;
    private final MasterReferences refs;

    public FactJournalService(FactJournalRepository repository, MasterCodeSequenceService codeSequenceService, MasterReferences refs,
                              FactJournalEntryRepository entryRepository) {
        super(repository, FactJournalRequest::toEntity, FactJournalResponse::from);
        this.repository = repository;
        this.codeSequenceService = codeSequenceService;
        this.refs = refs;
        this.entryRepository = entryRepository;
    }

    @Transactional
    @Override
    public FactJournalResponse create(FactJournalRequest request) {
        refs.costCenter(request.getCostCenterId());
        FactJournal entity = request.toEntity();
        LocalDate businessDate = entity.getJournalDate() != null
                ? entity.getJournalDate()
                : LocalDate.now();
        entity.setJournalDate(businessDate);
        entity.setJournalId(codeSequenceService.nextDateCode("JRN", businessDate));

        LocalDateTime now = LocalDateTime.now();
        if (entity.getCreatedAt() == null) entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        return FactJournalResponse.from(repository.save(entity));
    }

    /** 확정된 전표는 지울 수 없다. 작성중 전표는 소속 분개도 함께 지운다(고아 분개 방지). */
    @Transactional
    @Override
    public void deleteById(String id) {
        repository.findByIdForUpdate(id).ifPresent(journal -> {
            if (!"작성중".equals(journal.getStatus())) {
                throw BusinessRuleException.badRequest("확정된 전표는 삭제할 수 없습니다.");
            }
        });
        entryRepository.deleteByJournalId(id);
        super.deleteById(id);
    }

    /** 전표를 잠근 뒤 상태·분개·차대 균형을 검사하고 확정한다. */
    @Transactional
    public FactJournalResponse confirm(String journalId) {
        FactJournal journal = repository.findByIdForUpdate(journalId)
                .orElseThrow(() -> BusinessRuleException.notFound("전표를 찾을 수 없습니다."));
        if (!"작성중".equals(journal.getStatus())) {
            throw BusinessRuleException.badRequest("이미 확정된 전표입니다.");
        }
        if (entryRepository.countByJournalId(journalId) == 0) {
            throw BusinessRuleException.badRequest("분개가 없는 전표는 확정할 수 없습니다.");
        }
        BigDecimal debit = nullToZero(entryRepository.sumDebitByJournalId(journalId));
        BigDecimal credit = nullToZero(entryRepository.sumCreditByJournalId(journalId));
        if (debit.compareTo(credit) != 0 || debit.signum() == 0) {
            log.warn("전표 확정 거절: journalId={}, 차변={}, 대변={}", journalId, debit, credit);
            DecimalFormat won = new DecimalFormat("#,##0.##");
            throw BusinessRuleException.badRequest("차변 합계(" + won.format(debit) + "원)와 대변 합계("
                    + won.format(credit) + "원)가 같아야 확정할 수 있습니다.");
        }
        journal.setStatus("확정");
        journal.setConfirmedAt(LocalDateTime.now());
        log.info("전표 확정: journalId={}, 차변=대변={}", journalId, debit);
        return ResponseNames.fillOne(FactJournalResponse.from(repository.save(journal)));
    }

    private static BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}