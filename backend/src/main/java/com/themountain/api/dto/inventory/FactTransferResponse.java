package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactTransfer;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactTransfer 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactTransferResponse {
    private Long transferId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private String fromWarehouseId;
    private String fromWarehouseName;
    private String toWarehouseId;
    private String toWarehouseName;
    private Integer qty;
    private LocalDate transferDate;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactTransferResponse from(FactTransfer entity) {
        FactTransferResponse response = new FactTransferResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
