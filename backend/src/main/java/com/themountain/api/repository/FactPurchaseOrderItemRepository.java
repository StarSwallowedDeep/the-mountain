package com.themountain.api.repository;

import com.themountain.api.entity.FactPurchaseOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface FactPurchaseOrderItemRepository extends JpaRepository<FactPurchaseOrderItem, Long> {
    void deleteByPoId(String poId);

    /** 구매 주문의 품목 금액 합계. 품목이 없으면 0. */
    @Query("select coalesce(sum(i.amount), 0) from FactPurchaseOrderItem i where i.poId = :poId")
    BigDecimal sumAmountByPoId(@Param("poId") String poId);

    /** 구매 주문의 품목 수량 합계. 입고 수량 합계와 비교해 입고완료를 판단한다. 품목이 없으면 0. */
    @Query("select coalesce(sum(i.qty), 0) from FactPurchaseOrderItem i where i.poId = :poId")
    BigDecimal sumQtyByPoId(@Param("poId") String poId);

    /** 구매 주문의 소재별 품목 수량 합계. 해당 소재 품목이 없으면 0. */
    @Query("select coalesce(sum(i.qty), 0) from FactPurchaseOrderItem i where i.poId = :poId and i.materialId = :materialId")
    BigDecimal sumQtyByPoIdAndMaterialId(@Param("poId") String poId, @Param("materialId") Long materialId);
}
