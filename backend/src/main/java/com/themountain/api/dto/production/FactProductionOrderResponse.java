package com.themountain.api.dto.production;

import com.themountain.api.entity.FactProductionOrder;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactProductionOrder 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactProductionOrderResponse {
    private String prodOrderId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private Long factoryId;
    private String factoryName;
    private Integer orderQty;
    private LocalDate orderDate;
    private LocalDate dueDate;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactProductionOrderResponse from(FactProductionOrder entity) {
        FactProductionOrderResponse response = new FactProductionOrderResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
