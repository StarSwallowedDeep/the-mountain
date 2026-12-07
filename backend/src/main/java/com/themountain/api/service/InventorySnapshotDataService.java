package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.inventory.SnapInventoryResponse;
import com.themountain.api.repository.SnapInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
/** 재고 스냅샷 조회 전용. 데이터는 InventorySnapshotService 가 월말 기준으로 자동 생성한다(수동 등록·삭제 없음). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventorySnapshotDataService {
    private final SnapInventoryRepository snapshotRepository;

public Page<SnapInventoryResponse> listSnapshots(Pageable pageable) {
        return ResponseNames.fillPage(snapshotRepository.findAll(pageable).map(SnapInventoryResponse::from));
    }

public Optional<SnapInventoryResponse> getSnapshot(Long id) {
        return ResponseNames.fillOptional(snapshotRepository.findById(id).map(SnapInventoryResponse::from));
    }
}
