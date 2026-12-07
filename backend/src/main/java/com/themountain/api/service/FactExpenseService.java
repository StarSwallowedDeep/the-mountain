package com.themountain.api.service;

import com.themountain.api.dto.finance.FactExpenseRequest;
import com.themountain.api.dto.finance.FactExpenseResponse;
import com.themountain.api.entity.DimCostCenter;
import com.themountain.api.entity.FactExpense;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimCostCenterRepository;
import com.themountain.api.repository.FactExpenseRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ResponseNames;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** FactExpense의 조회·등록과 DTO 변환을 담당한다. 조직은 선택한 비용센터의 조직으로 채운다. */
@Service
public class FactExpenseService extends AbstractJpaDtoCrudService<FactExpense, Long, FactExpenseRequest, FactExpenseResponse> {
    private final MasterReferences refs;
    private final DimCostCenterRepository costCenterRepository;

    public FactExpenseService(FactExpenseRepository repository, MasterReferences refs, DimCostCenterRepository costCenterRepository) {
        super(repository, FactExpenseRequest::toEntity, FactExpenseResponse::from);
        this.refs = refs;
        this.costCenterRepository = costCenterRepository;
    }

    @Transactional
    @Override
    public FactExpenseResponse create(FactExpenseRequest request) {
        validate(request);
        DimCostCenter costCenter = costCenterRepository.findById(request.getCostCenterId())
                .orElseThrow(() -> BusinessRuleException.badRequest("선택한 비용센터을(를) 찾을 수 없습니다."));
        if (costCenter.getOrgId() == null) {
            throw BusinessRuleException.badRequest("비용센터에 조직이 지정되어 있지 않습니다.");
        }
        FactExpense entity = request.toEntity();
        entity.setOrgId(costCenter.getOrgId());
        return ResponseNames.fillOne(FactExpenseResponse.from(save(entity)));
    }

    @Override
    protected void validate(FactExpenseRequest request) {
        refs.costCenter(request.getCostCenterId());
        refs.account(request.getAccountId());
    }
}
