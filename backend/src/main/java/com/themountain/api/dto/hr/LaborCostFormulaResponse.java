package com.themountain.api.dto.hr;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/** 인건비 실적 계산식과 적용 요율 (화면 표시용) */
@Data
@Builder
public class LaborCostFormulaResponse {
    private int year;
    private List<Item> items;

    @Data
    @AllArgsConstructor
    public static class Item {
        private String label;
        private String rate;
        private String description;
    }
}
