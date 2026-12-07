package com.themountain.api.service;

import com.themountain.api.dto.finance.FactSalesPlanRequest;
import com.themountain.api.dto.finance.FactSalesPlanResponse;
import com.themountain.api.entity.FactSalesPlan;
import com.themountain.api.repository.FactSalesPlanRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import org.springframework.stereotype.Service;

/** FactSalesPlan의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactSalesPlanService extends AbstractJpaDtoCrudService<FactSalesPlan, Long, FactSalesPlanRequest, FactSalesPlanResponse> {
    private final MasterReferences refs;

    public FactSalesPlanService(FactSalesPlanRepository repository, MasterReferences refs) {
        super(repository, FactSalesPlanRequest::toEntity, FactSalesPlanResponse::from);
        this.refs = refs;
    }

    @Override
    protected void validate(FactSalesPlanRequest request) {
        refs.channel(request.getChannelId());
        refs.salesOrg(request.getSalesOrgId());
    }
}
