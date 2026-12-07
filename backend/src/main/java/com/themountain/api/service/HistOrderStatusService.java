package com.themountain.api.service;

import com.themountain.api.dto.history.HistOrderStatusResponse;
import com.themountain.api.entity.HistOrderStatus;
import com.themountain.api.repository.HistOrderStatusRepository;
import com.themountain.api.service.support.AbstractJpaDtoReadService;
import org.springframework.stereotype.Service;

// 주문 상태가 바뀔 때 OrderStatusHistoryService 등이 자동 기록 — 수동 등록·삭제 없음(CODING_GUIDE 2-9-1)
/** HistOrderStatus의 조회와 DTO 변환을 담당한다. */
@Service
public class HistOrderStatusService extends AbstractJpaDtoReadService<HistOrderStatus, Long, HistOrderStatusResponse> {

    public HistOrderStatusService(HistOrderStatusRepository repository) {
        super(repository, HistOrderStatusResponse::from);
    }
}
