package com.themountain.api.service;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.claim.ClaimRequest;
import com.themountain.api.dto.claim.ClaimResponse;
import com.themountain.api.entity.FactSalesOrder;
import com.themountain.api.repository.FactExchangeRepository;
import com.themountain.api.repository.FactReturnRepository;
import com.themountain.api.repository.FactSalesOrderRepository;
import com.themountain.api.service.support.TransactionReferences;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import com.themountain.api.service.support.OrderStatus;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClaimService {

    private static final int RETURN_EXCHANGE_LIMIT_DAYS = 1; // 배송완료 후 1일 이내

    private final FactSalesOrderRepository orderRepository;
    private final FactReturnRepository returnRepository;
    private final FactExchangeRepository exchangeRepository;
    private final CancelClaimService cancelClaimService;
    private final ReturnClaimService returnClaimService;
    private final ExchangeClaimService exchangeClaimService;
    private final TransactionReferences txRefs;

    @Transactional
    public ClaimResponse processClaim(String orderId, ClaimRequest req) {
        FactSalesOrder order = orderRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() -> BusinessRuleException.notFound("주문을 찾을 수 없습니다."));

        validateClaimType(order, req.getClaimType());
        txRefs.claimReason(req.getClaimReasonCd());

        return switch (req.getClaimType()) {
            case "취소" -> cancelClaimService.processCancel(order, req);
            case "반품" -> returnClaimService.processReturn(order, req);
            case "교환" -> exchangeClaimService.processExchange(order, req);
            default -> throw BusinessRuleException.badRequest("유효하지 않은 신청 유형입니다.");
        };
    }

    private void validateClaimType(FactSalesOrder order, String claimType) {
        switch (claimType) {
            case "취소" -> {
                if (!OrderStatus.PAID.equals(order.getStatus())) {
                    throw BusinessRuleException.badRequest("결제완료 상태의 주문만 취소할 수 있습니다. 현재 상태: " + order.getStatus());
                }
            }
            case "반품", "교환" -> {
                if (!OrderStatus.DELIVERED.equals(order.getStatus()) && !OrderStatus.EXCHANGE_COMPLETED.equals(order.getStatus())) {
                    throw BusinessRuleException.badRequest("배송완료 또는 교환완료 상태의 주문만 반품/교환 신청이 가능합니다. 현재 상태: " + order.getStatus());
                }
                // 1일 기간 제한 체크 (배송완료 또는 교환완료로 전환된 시각)
                if (order.getUpdatedAt() != null &&
                        order.getUpdatedAt().isBefore(LocalDateTime.now().minusDays(RETURN_EXCHANGE_LIMIT_DAYS))) {
                    String windowStart = OrderStatus.EXCHANGE_COMPLETED.equals(order.getStatus()) ? "교환완료 후" : "배송완료 후";
                    throw BusinessRuleException.badRequest("반품/교환 신청 기간이 지났습니다. (" + windowStart + " " + RETURN_EXCHANGE_LIMIT_DAYS + "일 이내)");
                }
                // 진행 중인 클레임이 있을 때만 중복 신청을 막는다. 완료된 교환 후에는 새 클레임을 허용한다.
                if (returnRepository.countActiveByOrderId(order.getOrderId()) > 0 ||
                        exchangeRepository.countActiveByOrderId(order.getOrderId()) > 0) {
                    throw BusinessRuleException.badRequest("현재 반품/교환 처리가 진행 중입니다. 기존 처리가 완료된 후 신청해주세요.");
                }
            }
            default -> throw BusinessRuleException.badRequest("유효하지 않은 신청 유형입니다.");
        }
    }
}
