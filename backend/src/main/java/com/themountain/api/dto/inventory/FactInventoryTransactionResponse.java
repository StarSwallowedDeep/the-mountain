package com.themountain.api.dto.inventory;

import com.themountain.api.entity.FactInventoryTransaction;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** FactInventoryTransaction 조회 응답 DTO. 기존 Entity와 동일한 JSON 필드명을 유지한다. */
@Data
public class FactInventoryTransactionResponse {
    private Long txnId;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private String locationType;
    private String locationId;
    private String locationName;
    private String txnType;
    private Integer qty;
    private String statusCode;
    private String refType;
    private String refId;
    private LocalDateTime txnDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactInventoryTransactionResponse from(FactInventoryTransaction entity) {
        FactInventoryTransactionResponse response = new FactInventoryTransactionResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
