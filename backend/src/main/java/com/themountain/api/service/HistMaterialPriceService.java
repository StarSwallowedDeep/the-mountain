package com.themountain.api.service;

import com.themountain.api.dto.history.HistMaterialPriceRequest;
import com.themountain.api.dto.history.HistMaterialPriceResponse;
import com.themountain.api.entity.HistMaterialPrice;
import com.themountain.api.repository.HistMaterialPriceRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import org.springframework.stereotype.Service;

/** HistMaterialPrice의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class HistMaterialPriceService extends AbstractJpaDtoCrudService<HistMaterialPrice, Long, HistMaterialPriceRequest, HistMaterialPriceResponse> {
    private final MasterReferences refs;

    public HistMaterialPriceService(HistMaterialPriceRepository repository, MasterReferences refs) {
        super(repository, HistMaterialPriceRequest::toEntity, HistMaterialPriceResponse::from);
        this.refs = refs;
    }

    @Override
    protected void validate(HistMaterialPriceRequest request) {
        refs.material(request.getMaterialId());
    }
}
