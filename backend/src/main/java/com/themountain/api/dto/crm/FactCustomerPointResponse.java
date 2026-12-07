package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactCustomerPoint;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** FactCustomerPoint 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactCustomerPointResponse {
    private Long pointTxnId;
    private String customerId;
    private Integer pointChange;
    private String reason;
    private String pointType;
    private LocalDateTime txnDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCustomerPointResponse from(FactCustomerPoint entity) {
        FactCustomerPointResponse response = new FactCustomerPointResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
