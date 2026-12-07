package com.themountain.api.dto.report;

import com.themountain.api.entity.MartSalesRepPerformance;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartSalesRepPerformance 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartSalesRepPerformanceResponse {
    private Long performanceId;
    private String employeeId;
    private String employeeName;
    private String yearMonth;
    private String assignedChannelId;
    private String assignedChannelName;
    private BigDecimal salesAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartSalesRepPerformanceResponse from(MartSalesRepPerformance entity) {
        MartSalesRepPerformanceResponse response = new MartSalesRepPerformanceResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
