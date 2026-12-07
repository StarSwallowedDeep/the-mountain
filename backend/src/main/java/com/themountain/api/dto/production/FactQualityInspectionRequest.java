package com.themountain.api.dto.production;
import com.themountain.api.dto.DateRange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.themountain.api.dto.DtoEntityMapper;
import com.themountain.api.entity.FactQualityInspection;
import lombok.Data;
import java.time.LocalDate;

/** FactQualityInspection 등록·수정 요청. 기존 Entity의 JSON 필드명과 타입 및 기본값을 유지한다. */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FactQualityInspectionRequest {
    @NotBlank(message = "lotId은(는) 필수입니다.")
    private String lotId;
    @NotNull(message = "inspectedQty은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "inspectedQty은(는) 0 이상이어야 합니다.")
    private Integer inspectedQty;
    @NotNull(message = "passedQty은(는) 필수입니다.")
    @jakarta.validation.constraints.PositiveOrZero(message = "passedQty은(는) 0 이상이어야 합니다.")
    private Integer passedQty;
    @NotNull(message = "inspectionDate은(는) 필수입니다.")
    @DateRange private LocalDate inspectionDate;
    @NotBlank(message = "inspectorEmployeeId은(는) 필수입니다.")
    private String inspectorEmployeeId;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @jakarta.validation.constraints.AssertTrue(message = "합격 수량은 검사 수량을 넘을 수 없습니다.")
    public boolean isPassedQtyWithinInspectedQty() {
        return inspectedQty == null || passedQty == null || passedQty <= inspectedQty;
    }

    public FactQualityInspection toEntity() {
        FactQualityInspection entity = new FactQualityInspection();
        DtoEntityMapper.copyNonNullProperties(this, entity);
        return entity;
    }
}
