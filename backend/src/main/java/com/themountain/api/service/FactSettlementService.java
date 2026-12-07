package com.themountain.api.service;

import com.themountain.api.dto.finance.FactSettlementRequest;
import com.themountain.api.dto.finance.FactSettlementResponse;
import com.themountain.api.entity.FactSettlement;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactSettlementRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ResponseNames;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FactSettlement의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactSettlementService extends AbstractJpaDtoCrudService<FactSettlement, Long, FactSettlementRequest, FactSettlementResponse> {
    private final MasterReferences refs;

    public FactSettlementService(FactSettlementRepository repository, MasterReferences refs) {
        super(repository, FactSettlementRequest::toEntity, FactSettlementResponse::from);
        this.refs = refs;
    }

    @Override
    @Transactional
    public FactSettlementResponse create(FactSettlementRequest request) {
        validate(request);
        if (request.getCommissionAmount().compareTo(request.getGrossSales()) > 0) {
            throw BusinessRuleException.badRequest("수수료는 총매출을 넘을 수 없습니다.");
        }
        FactSettlement entity = request.toEntity();
        // 정산금액은 서버가 계산한다(총매출 - 수수료)
        entity.setNetSettlement(entity.getGrossSales().subtract(entity.getCommissionAmount()));
        return ResponseNames.fillOne(FactSettlementResponse.from(save(entity)));
    }

    @Override
    protected void validate(FactSettlementRequest request) {
        refs.channel(request.getChannelId());
    }
}
