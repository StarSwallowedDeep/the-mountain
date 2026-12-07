package com.themountain.api.dto.inventory;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

/** 재고 스냅샷 생성 결과 요약 */
@Data
@Builder
public class SnapInventoryGenerateResponse {
    private LocalDate snapshotDate;

    // 생성된 행 수 (상품·위치 조합)
    private int rowCount;

    // 생성된 행의 수량 합계
    private long totalQty;
}