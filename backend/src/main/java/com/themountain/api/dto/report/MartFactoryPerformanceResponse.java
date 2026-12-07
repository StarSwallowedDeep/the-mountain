package com.themountain.api.dto.report;

import com.themountain.api.entity.MartFactoryPerformance;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartFactoryPerformance 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartFactoryPerformanceResponse {
    private Long perfId;
    private Long factoryId;
    private String factoryName;
    private String yearMonth;
    private Integer plannedQty;
    private Integer actualQty;
    private BigDecimal defectRate;
    private BigDecimal yieldRate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartFactoryPerformanceResponse from(MartFactoryPerformance entity) {
        MartFactoryPerformanceResponse response = new MartFactoryPerformanceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
