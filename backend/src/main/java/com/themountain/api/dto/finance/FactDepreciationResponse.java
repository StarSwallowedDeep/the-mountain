package com.themountain.api.dto.finance;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactDepreciation;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** FactDepreciation 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactDepreciationResponse {
    private Long depreciationId;
    private String assetId;
    private String assetName;
    private String yearMonth;
    private BigDecimal depreciationAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactDepreciationResponse from(FactDepreciation entity) {
        FactDepreciationResponse response = new FactDepreciationResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
