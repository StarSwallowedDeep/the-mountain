package com.themountain.api.dto.report;

import com.themountain.api.entity.MartCustomerSegment;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartCustomerSegment 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartCustomerSegmentResponse {
    private Long segmentId;
    private String customerId;
    private String rfmSegment;
    private LocalDate lastPurchaseDate;
    private Integer purchaseFrequency;
    private BigDecimal avgOrderValue;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartCustomerSegmentResponse from(MartCustomerSegment entity) {
        MartCustomerSegmentResponse response = new MartCustomerSegmentResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
