package com.themountain.api.dto.history;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.HistOrderStatus;
import lombok.Data;
import java.time.LocalDateTime;

/** HistOrderStatus 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class HistOrderStatusResponse {
    private Long histId;
    private String orderId;
    private String fromStatus;
    private String toStatus;
    private LocalDateTime changedAt;
    private String changedByType = "SYSTEM";
    private String changedById;
    private String memo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static HistOrderStatusResponse from(HistOrderStatus entity) {
        HistOrderStatusResponse response = new HistOrderStatusResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
