package com.themountain.api.service;

import com.themountain.api.dto.order.FactExchangeResponse;
import com.themountain.api.entity.FactExchange;
import com.themountain.api.repository.FactExchangeRepository;
import com.themountain.api.service.support.AbstractJpaDtoReadService;
import org.springframework.stereotype.Service;

/** FactExchange 조회와 Response DTO 변환을 담당한다. */
@Service
public class FactExchangeService extends AbstractJpaDtoReadService<FactExchange, Long, FactExchangeResponse> {
    public FactExchangeService(FactExchangeRepository repository) {
        super(repository, FactExchangeResponse::from);
    }
}
