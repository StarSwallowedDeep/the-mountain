package com.themountain.api.dto.finance;
import com.themountain.api.dto.DateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactJournal;
import lombok.Data;
import java.time.LocalDate;

/** FactJournal 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactJournalRequest {
    @NotNull(message = "journalDate은(는) 필수입니다.")
    @DateRange private LocalDate journalDate;
    @NotBlank(message = "설명은(는) 필수입니다.")
    @Size(max = 255, message = "설명은(는) 255자 이하여야 합니다.")
    private String description;
    private String costCenterId;
    public FactJournal toEntity() {
        FactJournal entity = new FactJournal();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
