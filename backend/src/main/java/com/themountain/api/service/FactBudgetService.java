package com.themountain.api.service;

import com.themountain.api.dto.finance.FactBudgetRequest;
import com.themountain.api.dto.finance.FactBudgetResponse;
import com.themountain.api.entity.FactBudget;
import com.themountain.api.repository.FactBudgetRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import org.springframework.stereotype.Service;

/** FactBudget의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactBudgetService extends AbstractJpaDtoCrudService<FactBudget, Long, FactBudgetRequest, FactBudgetResponse> {
    private final MasterReferences refs;

    public FactBudgetService(FactBudgetRepository repository, MasterReferences refs) {
        super(repository, FactBudgetRequest::toEntity, FactBudgetResponse::from);
        this.refs = refs;
    }

    @Override
    protected void validate(FactBudgetRequest request) {
        refs.organization(request.getOrgId());
        refs.account(request.getAccountId());
    }
}
