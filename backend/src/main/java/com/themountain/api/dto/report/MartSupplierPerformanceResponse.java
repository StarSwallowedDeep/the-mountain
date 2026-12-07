package com.themountain.api.dto.report;

import com.themountain.api.entity.MartSupplierPerformance;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartSupplierPerformance 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartSupplierPerformanceResponse {
    private Long perfId;
    private Long supplierId;
    private String supplierName;
    private String yearMonth;
    private BigDecimal onTimeRate;
    private BigDecimal defectRate;
    private Integer avgLeadTimeDays;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartSupplierPerformanceResponse from(MartSupplierPerformance entity) {
        MartSupplierPerformanceResponse response = new MartSupplierPerformanceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
