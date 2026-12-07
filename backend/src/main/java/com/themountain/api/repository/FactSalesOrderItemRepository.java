package com.themountain.api.repository;

import com.themountain.api.entity.FactSalesOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactSalesOrderItemRepository extends JpaRepository<FactSalesOrderItem, Long> {

    List<FactSalesOrderItem> findByOrderId(String orderId);

    // 구매 인증(품목 단위): 배송 이후 상태의 주문이며, 그 품목이 반품 접수·진행·완료되지 않았고 교환 진행 중이 아니어야 한다.
    // 주문 상태는 헤더에 클레임 결과가 섞이므로(일부 품목 반품 등) 헤더는 '배송 이후인지'만 보고 품목은 반품/교환 행으로 거른다.
    // 취소는 주문 전체 단위(상태 '취소')라 상태 목록에서 자연히 제외된다. 교환완료된 품목은 productId 가 새 상품으로 바뀌어 있다.
    @Query("""
        SELECT COUNT(i) > 0
        FROM FactSalesOrderItem i
        JOIN FactSalesOrder o ON i.orderId = o.orderId
        WHERE o.customerId = :customerId
          AND i.productId = :productId
          AND o.status IN ('배송완료', '구매확정', '반품접수', '반품완료', '수거중', '검수대기',
                           '교환상품준비중', '교환상품배송중', '교환완료')
          AND i.qty > COALESCE((SELECT SUM(r.qty) FROM FactReturn r WHERE r.orderItemSeq = i.orderItemSeq), 0)
          AND NOT EXISTS (SELECT 1 FROM FactExchange x
                          WHERE x.orderItemSeq = i.orderItemSeq AND x.status <> '교환완료')
    """)
    boolean existsPurchaseCompleted(
            @Param("customerId") String customerId,
            @Param("productId") String productId
    );

    // 주문 품목이 해당 고객의 주문에 속하는지 확인 (문의 등 본인 주문 한정 기능)
    @Query("""
        SELECT COUNT(i) > 0
        FROM FactSalesOrderItem i
        JOIN FactSalesOrder o ON i.orderId = o.orderId
        WHERE i.orderItemSeq = :orderItemSeq
          AND o.customerId = :customerId
    """)
    boolean existsByOrderItemSeqAndCustomerId(
            @Param("orderItemSeq") Long orderItemSeq,
            @Param("customerId") String customerId
    );
}
