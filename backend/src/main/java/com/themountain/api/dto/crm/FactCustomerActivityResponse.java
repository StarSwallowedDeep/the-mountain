package com.themountain.api.dto.crm;

import com.themountain.api.entity.FactCustomerActivity;
import com.themountain.api.dto.DtoEntityMapper;
import lombok.Data;
import java.time.LocalDateTime;

/** FactCustomerActivity 조회 응답 DTO. 기존 API JSON 필드명을 유지한다. */
@Data
public class FactCustomerActivityResponse {
    private Long activityId;
    private String customerId;
    private String activityType;
    private LocalDateTime activityDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactCustomerActivityResponse from(FactCustomerActivity entity) {
        FactCustomerActivityResponse response = new FactCustomerActivityResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
