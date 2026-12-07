package com.themountain.api.repository;

import com.themountain.api.entity.FactPurchaseReceipt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface FactPurchaseReceiptRepository extends JpaRepository<FactPurchaseReceipt, Long> {
    /** 구매 주문의 입고 수량 합계. 입고가 없으면 0. */
    @Query("select coalesce(sum(r.receivedQty), 0) from FactPurchaseReceipt r where r.poId = :poId")
    BigDecimal sumReceivedQtyByPoId(@Param("poId") String poId);

    /** 구매 주문의 소재별 입고 수량 합계. 입고가 없으면 0. */
    @Query("select coalesce(sum(r.receivedQty), 0) from FactPurchaseReceipt r where r.poId = :poId and r.materialId = :materialId")
    BigDecimal sumReceivedQtyByPoIdAndMaterialId(@Param("poId") String poId, @Param("materialId") Long materialId);

    boolean existsByPoId(String poId);
}
