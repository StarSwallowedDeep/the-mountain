package com.themountain.api.service;

import com.themountain.api.dto.inventory.SnapInventoryGenerateResponse;
import com.themountain.api.entity.SnapInventory;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.FactInventoryTransactionRepository;
import com.themountain.api.repository.SnapInventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 재고 스냅샷 자동 생성.
 * 재고 원장(fact_inventory_transaction)의 qty(증감, 부호 포함)를 기준일 말일까지(거래일시 < 기준일 다음날 0시)
 * 상품·위치별로 합산한다. 재고 상태(정상/반품 등)는 가리지 않는 실물 보유 수량이고,
 * 판매 가능 수량(InventoryService: 창고의 정상·상태 없음만)은 이 값의 부분집합이다. 합계가 0 이하인 조합은 만들지 않는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventorySnapshotService {
    private final FactInventoryTransactionRepository ledgerRepository;
    private final SnapInventoryRepository snapshotRepository;

    // 기준일의 스냅샷을 다시 만든다 (같은 날짜의 기존 행은 삭제 후 재생성)
    @Transactional
    public SnapInventoryGenerateResponse generate(String snapshotDateText) {
        LocalDate date = parse(snapshotDateText);
        if (date.isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("미래 날짜의 스냅샷은 만들 수 없습니다.");
        }

        List<Object[]> sums = ledgerRepository.sumOnHandByLocationBefore(date.plusDays(1).atStartOfDay());

        snapshotRepository.deleteBySnapshotDate(date);
        snapshotRepository.flush();

        LocalDateTime now = LocalDateTime.now();
        List<SnapInventory> rows = new ArrayList<>(sums.size());
        long total = 0;
        for (Object[] s : sums) {
            long qty = ((Number) s[3]).longValue();
            SnapInventory row = new SnapInventory();
            row.setSnapshotDate(date);
            row.setProductId((String) s[0]);
            row.setLocationType((String) s[1]);
            row.setLocationId((String) s[2]);
            row.setQtyOnHand((int) qty);
            row.setCreatedAt(now);
            row.setUpdatedAt(now);
            rows.add(row);
            total += qty;
        }
        snapshotRepository.saveAll(rows);
        log.info("[InventorySnapshot] 생성 snapshotDate={} rows={} totalQty={}", date, rows.size(), total);

        return SnapInventoryGenerateResponse.builder()
                .snapshotDate(date)
                .rowCount(rows.size())
                .totalQty(total)
                .build();
    }

    private LocalDate parse(String text) {
        if (text == null || text.isBlank()) {
            throw BusinessRuleException.badRequest("스냅샷 기준일(YYYY-MM-DD)이 필요합니다.");
        }
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeException ex) {
            throw BusinessRuleException.badRequest("기준일 형식이 올바르지 않습니다. (예: 2026-10-31)");
        }
    }
}