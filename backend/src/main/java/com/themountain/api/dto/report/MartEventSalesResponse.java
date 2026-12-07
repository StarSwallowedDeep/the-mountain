package com.themountain.api.dto.report;

import com.themountain.api.entity.MartEventSales;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** MartEventSales 조회 응답 DTO. 기존 API JSON 필드명과 타입을 유지한다. */
@Data
public class MartEventSalesResponse {
    private Long eventSalesId;
    private Long eventId;
    private String eventName;
    private String productId;
    private String productName;
    private String productColor;
    private String productSize;
    private String channelId;
    private String channelName;
    private BigDecimal salesAmount;
    private Integer salesQty;
    private BigDecimal vsNormalUplift;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static MartEventSalesResponse from(MartEventSales entity) {
        MartEventSalesResponse response = new MartEventSalesResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
