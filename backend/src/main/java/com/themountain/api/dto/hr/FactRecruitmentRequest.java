package com.themountain.api.dto.hr;
import com.themountain.api.dto.DateRange;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.entity.FactRecruitment;
import com.themountain.api.dto.DtoEntityMapper;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

/** FactRecruitment 등록 요청 DTO. PK는 서버/DB가 관리하고 기존 필드명을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactRecruitmentRequest {
    @NotBlank(message = "employeeId은(는) 필수입니다.")
    private String employeeId;

    @NotBlank(message = "recruitChannelId은(는) 필수입니다.")
    private String recruitChannelId;

    @NotNull(message = "applyDate은(는) 필수입니다.")
    @DateRange private LocalDate applyDate;

    public FactRecruitment toEntity() {
        FactRecruitment entity = new FactRecruitment();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
