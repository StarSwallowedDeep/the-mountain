package com.themountain.api.service;

import com.themountain.api.dto.order.FactReturnResponse;
import com.themountain.api.entity.FactReturn;
import com.themountain.api.repository.FactReturnRepository;
import com.themountain.api.service.support.AbstractJpaDtoReadService;
import org.springframework.stereotype.Service;

/** FactReturn 조회와 Response DTO 변환을 담당한다. */
@Service
public class FactReturnService extends AbstractJpaDtoReadService<FactReturn, Long, FactReturnResponse> {
    public FactReturnService(FactReturnRepository repository) {
        super(repository, FactReturnResponse::from);
    }
}
