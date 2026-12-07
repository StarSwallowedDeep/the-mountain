package com.themountain.api.dto.store;
import com.themountain.api.dto.DateRange;

import com.themountain.api.entity.FactStoreDaily;
import com.themountain.api.dto.DtoEntityMapper;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.*;

/** FactStoreDaily 등록 요청 DTO. DB 생성 PK는 요청에서 받지 않는다. 기존 업무 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactStoreDailyRequest {
    @NotNull(message = "storeId은(는) 필수입니다.")
    private Long storeId;
    @NotNull(message = "reportDate은(는) 필수입니다.")
    @DateRange private LocalDate reportDate;
    @NotBlank(message = "오픈 시간은 필수입니다.")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "오픈 시간은 HH:mm 형식이어야 합니다.")
    private String openTime;
    @NotBlank(message = "마감 시간은 필수입니다.")
    @Pattern(regexp = "^([01]\\d|2[0-3]):[0-5]\\d$", message = "마감 시간은 HH:mm 형식이어야 합니다.")
    private String closeTime;
    @NotNull(message = "직원 수는 필수입니다.")
    @Min(value = 0, message = "직원 수는 0 이상이어야 합니다.")
    private Integer staffCount;
    public FactStoreDaily toEntity() {
        FactStoreDaily entity = new FactStoreDaily();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
