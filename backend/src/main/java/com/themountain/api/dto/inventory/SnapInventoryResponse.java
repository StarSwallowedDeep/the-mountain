package com.themountain.api.dto.inventory;

import com.themountain.api.entity.SnapInventory;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** SnapInventory 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class SnapInventoryResponse {
    private Long snapshotId;
    private LocalDate snapshotDate;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private String locationType;
    private String locationId;
    private String locationName;
    private Integer qtyOnHand;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SnapInventoryResponse from(SnapInventory entity) {
        SnapInventoryResponse response = new SnapInventoryResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
