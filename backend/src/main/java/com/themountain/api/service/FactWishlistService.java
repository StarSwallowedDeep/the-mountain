package com.themountain.api.service;

import com.themountain.api.dto.crm.FactWishlistResponse;
import com.themountain.api.entity.FactWishlist;
import com.themountain.api.repository.FactWishlistRepository;
import com.themountain.api.service.support.AbstractJpaDtoReadService;
import org.springframework.stereotype.Service;

/** FactWishlist 조회와 Response DTO 변환을 담당한다. */
@Service
public class FactWishlistService extends AbstractJpaDtoReadService<FactWishlist, Long, FactWishlistResponse> {
    public FactWishlistService(FactWishlistRepository repository) {
        super(repository, FactWishlistResponse::from);
    }
}
