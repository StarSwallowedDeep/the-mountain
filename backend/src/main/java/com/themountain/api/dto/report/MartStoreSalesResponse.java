package com.themountain.api.dto.report;

import com.themountain.api.entity.MartStoreSales;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartStoreSales 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartStoreSalesResponse {
    private Long storeSalesId;
    private Long storeId;
    private String storeName;
    private LocalDate saleDate;
    private BigDecimal salesAmount;
    private Integer transactionCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartStoreSalesResponse from(MartStoreSales entity) {
        MartStoreSalesResponse response = new MartStoreSalesResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
