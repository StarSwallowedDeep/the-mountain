package com.themountain.api.service;

import com.themountain.api.dto.finance.FactAccountsReceivableRequest;
import com.themountain.api.dto.finance.FactAccountsReceivableResponse;
import com.themountain.api.entity.FactAccountsReceivable;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactAccountsReceivableRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ResponseNames;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

/** FactAccountsReceivable의 조회·등록과 DTO 변환, 회수 등록을 담당한다. */
@Slf4j
@Service
public class FactAccountsReceivableService extends AbstractJpaDtoCrudService<FactAccountsReceivable, Long, FactAccountsReceivableRequest, FactAccountsReceivableResponse> {
    private static final String STATUS_OUTSTANDING = "미수";
    private static final String STATUS_COLLECTED = "회수완료";

    private final MasterReferences refs;
    private final FactAccountsReceivableRepository receivableRepository;

    public FactAccountsReceivableService(FactAccountsReceivableRepository repository, MasterReferences refs) {
        super(repository, FactAccountsReceivableRequest::toEntity, FactAccountsReceivableResponse::from);
        this.refs = refs;
        this.receivableRepository = repository;
    }

    @Override
    protected void validate(FactAccountsReceivableRequest request) {
        refs.channel(request.getChannelId());
    }

    // 회수 내역이 있는 매출채권은 삭제할 수 없다.
    @Override
    @Transactional
    public void deleteById(Long id) {
        FactAccountsReceivable receivable = findById(id).orElse(null);
        if (receivable != null && (STATUS_COLLECTED.equals(receivable.getStatus())
                || (receivable.getCollectedAmount() != null && receivable.getCollectedAmount().signum() > 0))) {
            throw BusinessRuleException.badRequest("회수 내역이 있는 매출채권은 삭제할 수 없습니다.");
        }
        super.deleteById(id);
    }

    // 상태·회수금액은 서버가 정한다: 미수, 회수금액 0 으로 시작해 회수 등록으로만 바뀐다.
    @Override
    @Transactional
    public FactAccountsReceivableResponse create(FactAccountsReceivableRequest request) {
        validate(request);
        FactAccountsReceivable entity = request.toEntity();
        entity.setStatus(STATUS_OUTSTANDING);
        entity.setCollectedAmount(BigDecimal.ZERO);
        return ResponseNames.fillOne(FactAccountsReceivableResponse.from(save(entity)));
    }

    // 회수 등록: 행을 먼저 잠근 뒤 검사한다. 누적 회수금액이 청구금액에 이르면 회수완료.
    @Transactional
    public FactAccountsReceivableResponse collect(Long id, BigDecimal amount) {
        FactAccountsReceivable receivable = receivableRepository.findByIdForUpdate(id)
                .orElseThrow(() -> BusinessRuleException.notFound("매출채권을 찾을 수 없습니다."));
        if (!STATUS_OUTSTANDING.equals(receivable.getStatus())) {
            throw BusinessRuleException.badRequest("미수 상태의 매출채권만 회수할 수 있습니다.");
        }
        if (amount.signum() <= 0) {
            throw BusinessRuleException.badRequest("회수 금액은 0보다 커야 합니다.");
        }
        BigDecimal collected = receivable.getCollectedAmount() == null ? BigDecimal.ZERO : receivable.getCollectedAmount();
        BigDecimal remaining = receivable.getAmount().subtract(collected);
        if (amount.compareTo(remaining) > 0) {
            log.warn("[Finance] 회수 금액 초과 arId={} 청구={} 기회수={} 요청={}", id, receivable.getAmount(), collected, amount);
            throw BusinessRuleException.badRequest("회수 금액이 남은 금액을 넘을 수 없습니다. (남은 금액 "
                    + remaining.stripTrailingZeros().toPlainString() + "원)");
        }
        BigDecimal total = collected.add(amount);
        receivable.setCollectedAmount(total);
        if (total.compareTo(receivable.getAmount()) >= 0) {
            receivable.setStatus(STATUS_COLLECTED);
            receivable.setCollectedDate(LocalDate.now());
        }
        log.info("[Finance] 매출채권 회수 arId={} 회수={} 누적={} 상태={}", id, amount, total, receivable.getStatus());
        return ResponseNames.fillOne(FactAccountsReceivableResponse.from(save(receivable)));
    }
}
