package com.themountain.api.dto.order;

import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactReturn;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** FactReturn 조회 응답. 기존 Entity의 JSON 필드명과 타입을 유지한다. */
@Data
public class FactReturnResponse {
    private Long returnId;
    private Long orderItemSeq;
    private Integer qty;
    private String reason;
    private LocalDate returnDate;
    private String status;
    private String claimReasonCd;
    private String claimReasonName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static FactReturnResponse from(FactReturn entity) {
        FactReturnResponse response = new FactReturnResponse();
        DtoEntityMapper.copyAllProperties(entity, response);
        return response;
    }
}
