package com.themountain.api.dto.store;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactStoreFootfall;
import com.themountain.api.dto.DtoEntityMapper;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;

/** FactStoreFootfall 등록 요청 DTO. DB 생성 PK는 요청에서 받지 않는다. 기존 업무 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactStoreFootfallRequest {
    @NotNull(message = "storeId은(는) 필수입니다.")
    private Long storeId;
    @NotNull(message = "visitDate은(는) 필수입니다.")
    @DateRange private LocalDate visitDate;
    @NotNull(message = "visitorCount은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "visitorCount은(는) 0 이상이어야 합니다.")
    private Integer visitorCount;
    public FactStoreFootfall toEntity() {
        FactStoreFootfall entity = new FactStoreFootfall();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
