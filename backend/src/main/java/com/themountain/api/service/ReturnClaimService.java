package com.themountain.api.service;

import com.themountain.api.dto.claim.ClaimRequest;
import com.themountain.api.dto.claim.ClaimResponse;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.entity.FactReturn;
import com.themountain.api.repository.FactSalesOrderRepository;
import com.themountain.api.repository.FactReturnRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.themountain.api.service.support.OrderStatus;

/**
 * 주문 반품 접수 흐름을 담당한다.
 * ClaimService.processClaim()에서 시작된 기존 트랜잭션에 필수 참여한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReturnClaimService {

    private final FactReturnRepository returnRepository;
    private final FactSalesOrderRepository orderRepository;
    private final OrderStatusHistoryService orderStatusHistoryService;
    private final ClaimItemSelectionService claimItemSelectionService;

    @Transactional(propagation = Propagation.MANDATORY)
    public ClaimResponse processReturn(FactSalesOrder order, ClaimRequest req) {
        List<ClaimItemSelectionService.ClaimLine> lines = claimItemSelectionService.getClaimLines(
                order.getOrderId(), req.getOrderItemSeqs(), req.getQuantities());
        LocalDateTime now = LocalDateTime.now();
        long lastReturnId = 0L;

        for (ClaimItemSelectionService.ClaimLine line : lines) {
            Long seq = line.orderItemSeq();

            FactReturn ret = new FactReturn();
            ret.setOrderItemSeq(seq);
            ret.setQty(line.qty());
            ret.setReason(req.getReason());
            ret.setClaimReasonCd(req.getClaimReasonCd() != null ? req.getClaimReasonCd() : "CHANGE_MIND");
            ret.setReturnDate(LocalDate.now());
            ret.setStatus("접수");
            lastReturnId = returnRepository.save(ret).getReturnId();
            log.info("[Return] 반품 접수 returnId={} orderId={} orderItemSeq={} qty={}",
                    lastReturnId, order.getOrderId(), seq, line.qty());
        }

        // 주문 상태 → 반품접수 및 상태 이력 기록
        String previousStatus = order.getStatus();
        order.setStatus(OrderStatus.RETURN_REQUESTED);
        orderRepository.save(order);
        orderStatusHistoryService.recordOrderStatusHist(order.getOrderId(), previousStatus, OrderStatus.RETURN_REQUESTED,
                "CUSTOMER", order.getCustomerId(), "고객 반품 신청", now);

        return ClaimResponse.builder()
                .claimId(lastReturnId)
                .claimType("반품")
                .status("접수")
                .message("반품 신청이 완료되었습니다.")
                .build();
    }
}
