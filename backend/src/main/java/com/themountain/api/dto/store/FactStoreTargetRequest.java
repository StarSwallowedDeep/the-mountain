package com.themountain.api.dto.store;

import com.themountain.api.entity.FactStoreTarget;
import com.themountain.api.dto.DtoEntityMapper;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import com.themountain.api.dto.ValidationPatterns;
import lombok.Data;
import java.math.BigDecimal;
import java.time.*;

/** FactStoreTarget 등록 요청 DTO. DB 생성 PK는 요청에서 받지 않는다. 기존 업무 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactStoreTargetRequest {
    @NotNull(message = "storeId은(는) 필수입니다.")
    private Long storeId;
    @NotBlank(message = "yearMonth은(는) 필수입니다.")
    @Pattern(regexp = ValidationPatterns.YEAR_MONTH, message = "연월은 YYYY-MM 형식이어야 합니다.")
    private String yearMonth;
    @NotNull(message = "targetAmount은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "targetAmount은(는) 0 이상이어야 합니다.")
    private BigDecimal targetAmount;
    public FactStoreTarget toEntity() {
        FactStoreTarget entity = new FactStoreTarget();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
