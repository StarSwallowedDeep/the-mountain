package com.themountain.api.service;

import com.themountain.api.dto.crm.FactCartResponse;
import com.themountain.api.entity.FactCart;
import com.themountain.api.repository.FactCartRepository;
import com.themountain.api.service.support.AbstractJpaDtoReadService;
import org.springframework.stereotype.Service;

/** FactCart 조회와 Response DTO 변환을 담당한다. */
@Service
public class FactCartService extends AbstractJpaDtoReadService<FactCart, Long, FactCartResponse> {
    public FactCartService(FactCartRepository repository) {
        super(repository, FactCartResponse::from);
    }
}
