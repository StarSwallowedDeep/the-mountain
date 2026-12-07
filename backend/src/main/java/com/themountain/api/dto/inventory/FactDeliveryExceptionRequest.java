package com.themountain.api.dto.inventory;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactDeliveryException;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 등록 요청 DTO. 자동 생성 PK는 요청에서 받지 않으며 기존 API 필드명은 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactDeliveryExceptionRequest {
    @NotBlank(message = "deliveryId은(는) 필수입니다.")
    @Size(max = 255, message = "deliveryId은(는) 255자 이하여야 합니다.")
    private String deliveryId;

    @NotBlank(message = "exceptionType은(는) 필수입니다.")
    @Size(max = 255, message = "exceptionType은(는) 255자 이하여야 합니다.")
    private String exceptionType;

    @Size(max = 255, message = "claimReasonCd은(는) 255자 이하여야 합니다.")
    private String claimReasonCd;

    private Integer attemptNo = 1;

    @NotNull(message = "occurredAt은(는) 필수입니다.")
    @DateRange private LocalDateTime occurredAt;

    @Size(max = 255, message = "resolution은(는) 255자 이하여야 합니다.")
    private String resolution;

    @DateRange private LocalDateTime resolvedAt;

    @Size(max = 255, message = "memo은(는) 255자 이하여야 합니다.")
    private String memo;

    @com.fasterxml.jackson.annotation.JsonIgnore
    @jakarta.validation.constraints.AssertTrue(message = "해결일시는 발생일시보다 빠를 수 없습니다.")
    public boolean isResolvedAtNotBeforeOccurredAt() {
        return occurredAt == null || resolvedAt == null || !resolvedAt.isBefore(occurredAt);
    }

    public FactDeliveryException toEntity() {
        FactDeliveryException entity = new FactDeliveryException();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
