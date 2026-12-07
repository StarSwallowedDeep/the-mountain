package com.themountain.api.service;

import com.themountain.api.entity.FactDelivery;
import com.themountain.api.entity.FactDeliveryTracking;
import com.themountain.api.repository.FactDeliveryRepository;
import com.themountain.api.repository.FactDeliveryTrackingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import com.themountain.api.service.support.OrderStatus;

/**
 * 배송 자동 채움(택배사·운송장·출고일·완료일·추적 행)을 한 곳에 모은다.
 * 일반 주문 배송(DeliveryScheduler)과 교환 상품 배송(ExchangeService)이 같이 쓴다.
 * 자체 트랜잭션을 만들지 않고 호출한 건별 트랜잭션에 참여한다. 이미 채워진 값은 덮어쓰지 않는다(멱등).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryAutomationService {
    public static final String TYPE_NORMAL = "NORMAL";
    public static final String TYPE_EXCHANGE = "EXCHANGE";

    private final FactDeliveryRepository deliveryRepository;
    private final FactDeliveryTrackingRepository deliveryTrackingRepository;
    private final MasterCodeSequenceService codeSequenceService;

    @Value("${delivery.default-carrier:CJ대한통운}")
    private String defaultCarrier;

    /** 배송을 '배송중'으로 바꾸며 택배사·운송장·출고일을 비어 있을 때만 채우고 '집화' 추적 행을 남긴다. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void startShipping(FactDelivery delivery, LocalDateTime now) {
        delivery.setStatus(OrderStatus.SHIPPING);
        if (isBlank(delivery.getCarrier())) delivery.setCarrier(defaultCarrier);
        // 운송장 채번은 시퀀스 행을 잠그므로 트랜잭션 끝쪽에서 호출해 잠금 시간을 줄인다.
        if (isBlank(delivery.getTrackingNo())) delivery.setTrackingNo(codeSequenceService.nextTrackingNo());
        if (delivery.getShippedDate() == null) delivery.setShippedDate(now.toLocalDate());
        deliveryRepository.save(delivery);
        recordTracking(delivery.getDeliveryId(), "집화", now);
    }

    /** 배송을 '배송완료'로 바꾸며 완료일을 비어 있을 때만 채우고 '배송완료' 추적 행을 남긴다. */
    @Transactional(propagation = Propagation.MANDATORY)
    public void completeDelivery(FactDelivery delivery, LocalDateTime now) {
        delivery.setStatus(OrderStatus.DELIVERED);
        if (delivery.getDeliveredDate() == null) delivery.setDeliveredDate(now.toLocalDate());
        deliveryRepository.save(delivery);
        recordTracking(delivery.getDeliveryId(), OrderStatus.DELIVERED, now);
    }

    /** 교환 상품 배송 행(EXCHANGE, 원 배송이 있으면 parent 연결)을 만들고 곧바로 배송중으로 시작한다. */
    @Transactional(propagation = Propagation.MANDATORY)
    public FactDelivery startExchangeDelivery(String orderId, LocalDateTime now) {
        FactDelivery delivery = new FactDelivery();
        delivery.setDeliveryId("DEL" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        delivery.setOrderId(orderId);
        delivery.setDeliveryType(TYPE_EXCHANGE);
        deliveryRepository.findByOrderIdAndDeliveryType(orderId, TYPE_NORMAL)
                .ifPresent(parent -> delivery.setParentDeliveryId(parent.getDeliveryId()));
        delivery.setCreatedAt(now);
        delivery.setUpdatedAt(now);
        startShipping(delivery, now);
        return delivery;
    }

    /** 같은 상태의 추적 행이 이미 있으면 다시 만들지 않는다. 위치는 택배사 연동이 없어 비워 둔다. */
    private void recordTracking(String deliveryId, String status, LocalDateTime now) {
        if (deliveryTrackingRepository.existsByDeliveryIdAndStatus(deliveryId, status)) return;
        FactDeliveryTracking tracking = new FactDeliveryTracking();
        tracking.setDeliveryId(deliveryId);
        tracking.setStatus(status);
        tracking.setTrackedAt(now);
        deliveryTrackingRepository.save(tracking);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
