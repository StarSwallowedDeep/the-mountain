package com.themountain.api.service;

import com.themountain.api.dto.crm.FactWishlistResponse;
import com.themountain.api.entity.FactWishlist;
import com.themountain.api.repository.FactWishlistRepository;
import com.themountain.api.service.support.ResponseNames;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WishlistService {

    private final FactWishlistRepository wishlistRepository;

    @Transactional(readOnly = true)
    public List<FactWishlistResponse> getWishlist(String customerId) {
        return ResponseNames.fillList(wishlistRepository.findByCustomerIdOrderByAddedAtDesc(customerId).stream()
                .map(FactWishlistResponse::from)
                .toList());
    }

    @Transactional(readOnly = true)
    public boolean isWished(String customerId, String productId) {
        return wishlistRepository.existsByCustomerIdAndProductId(customerId, productId);
    }

    @Transactional
    public boolean toggle(String customerId, String productId) {
        return wishlistRepository.findByCustomerIdAndProductId(customerId, productId)
                .map(w -> { wishlistRepository.delete(w); return false; }) // 찜 해제
                .orElseGet(() -> {
                    FactWishlist w = new FactWishlist();
                    w.setCustomerId(customerId);
                    w.setProductId(productId);
                    w.setAddedAt(LocalDateTime.now());
                    w.setCreatedAt(LocalDateTime.now());
                    w.setUpdatedAt(LocalDateTime.now());
                    wishlistRepository.save(w);
                    return true; // 찜 추가
                });
    }
}
