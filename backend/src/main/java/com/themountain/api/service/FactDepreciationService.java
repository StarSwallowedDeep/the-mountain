package com.themountain.api.service;

import com.themountain.api.dto.finance.FactDepreciationRequest;
import com.themountain.api.dto.finance.FactDepreciationResponse;
import com.themountain.api.entity.FactDepreciation;
import com.themountain.api.repository.FactDepreciationRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import org.springframework.stereotype.Service;

/** FactDepreciation의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactDepreciationService extends AbstractJpaDtoCrudService<FactDepreciation, Long, FactDepreciationRequest, FactDepreciationResponse> {
    private final MasterReferences refs;

    public FactDepreciationService(FactDepreciationRepository repository, MasterReferences refs) {
        super(repository, FactDepreciationRequest::toEntity, FactDepreciationResponse::from);
        this.refs = refs;
    }

    @Override
    protected void validate(FactDepreciationRequest request) {
        refs.fixedAsset(request.getAssetId());
    }
}
