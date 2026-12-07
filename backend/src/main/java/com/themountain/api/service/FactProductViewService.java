package com.themountain.api.service;

import com.themountain.api.dto.crm.FactProductViewRequest;
import com.themountain.api.dto.crm.FactProductViewResponse;
import com.themountain.api.entity.FactProductView;
import com.themountain.api.repository.FactProductViewRepository;
import com.themountain.api.service.support.AbstractJpaDtoCrudService;
import com.themountain.api.service.support.MasterReferences;
import com.themountain.api.service.support.ProductReferences;
import org.springframework.stereotype.Service;

/** FactProductView의 조회·등록과 DTO 변환을 담당한다. */
@Service
public class FactProductViewService extends AbstractJpaDtoCrudService<FactProductView, Long, FactProductViewRequest, FactProductViewResponse> {
    private final MasterReferences refs;
    private final ProductReferences products;

    public FactProductViewService(FactProductViewRepository repository, MasterReferences refs, ProductReferences products) {
        super(repository, FactProductViewRequest::toEntity, FactProductViewResponse::from);
        this.refs = refs;
        this.products = products;
    }

    @Override
    protected void validate(FactProductViewRequest request) {
        refs.customer(request.getCustomerId());
        products.product(request.getProductId());
    }
}
