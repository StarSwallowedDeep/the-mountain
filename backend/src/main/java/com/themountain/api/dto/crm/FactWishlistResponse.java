package com.themountain.api.dto.crm;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactWishlist;
import lombok.Data;
import java.time.LocalDateTime;

/** FactWishlist 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactWishlistResponse {
    private Long wishlistId;
    private String customerId;
    private String productId;
    private String productName;
    private LocalDateTime addedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactWishlistResponse from(FactWishlist entity) {
        FactWishlistResponse response = new FactWishlistResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
