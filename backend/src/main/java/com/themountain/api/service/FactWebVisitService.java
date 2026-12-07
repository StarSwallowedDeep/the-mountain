package com.themountain.api.service;

import com.themountain.api.dto.crm.FactWebVisitRequest;
import com.themountain.api.dto.crm.FactWebVisitResponse;
import com.themountain.api.entity.FactWebVisit;
import com.themountain.api.repository.FactWebVisitRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import org.springframework.stereotype.Service;

/** FactWebVisit의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactWebVisitService extends AbstractJpaDtoCrudService<FactWebVisit, Long, FactWebVisitRequest, FactWebVisitResponse> {
    private final MasterReferences refs;

    public FactWebVisitService(FactWebVisitRepository repository, MasterReferences refs) {
        super(repository, FactWebVisitRequest::toEntity, FactWebVisitResponse::from);
        this.refs = refs;
    }

    @Override
    protected void validate(FactWebVisitRequest request) {
        refs.customer(request.getCustomerId());
        refs.channel(request.getChannelId());
    }
}
