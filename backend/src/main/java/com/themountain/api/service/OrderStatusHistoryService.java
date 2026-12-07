package com.themountain.api.service;

import com.themountain.api.entity.HistOrderStatus;
import com.themountain.api.repository.HistOrderStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** 주문 상태 변경 이력의 저장을 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderStatusHistoryService {
    private final HistOrderStatusRepository orderStatusHistRepository;

    @Transactional
    public void recordOrderStatusHist(
            String orderId,
            String fromStatus,
            String toStatus,
            String changedByType,
            String changedById,
            LocalDateTime now
    ) {
        recordOrderStatusHist(orderId, fromStatus, toStatus, changedByType, changedById, null, now);
    }

    /** 변경 사유(memo)를 함께 남기는 이력 저장. */
    @Transactional
    public void recordOrderStatusHist(
            String orderId,
            String fromStatus,
            String toStatus,
            String changedByType,
            String changedById,
            String memo,
            LocalDateTime now
    ) {
        HistOrderStatus hist = new HistOrderStatus();

        hist.setOrderId(orderId);
        hist.setFromStatus(fromStatus);
        hist.setToStatus(toStatus);
        hist.setChangedAt(now);
        hist.setChangedByType(changedByType);
        hist.setChangedById(changedById);
        hist.setMemo(memo);

        orderStatusHistRepository.save(hist);
    }
}
