package com.themountain.api.repository;

import com.themountain.api.entity.FactInventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface FactInventoryTransactionRepository extends JpaRepository<FactInventoryTransaction, Long> {

    /** 판매 가능 재고: 해당 창고의 상태가 null 또는 '정상'인 원장 합계 (행이 없으면 null) */
    @Query("select sum(t.qty) from FactInventoryTransaction t " +
           "where t.productId = :productId and t.locationType = '창고' and t.locationId = :warehouseId " +
           "and (t.statusCode is null or t.statusCode = '정상')")
    Long sumSellableQty(@Param("productId") String productId, @Param("warehouseId") String warehouseId);

    /** 위치(창고 또는 매장) 하나의 정상 재고 합계 (행이 없으면 null) */
    @Query("select sum(t.qty) from FactInventoryTransaction t " +
           "where t.productId = :productId and t.locationType = :locationType and t.locationId = :locationId " +
           "and (t.statusCode is null or t.statusCode = '정상')")
    Long sumQtyAtLocation(@Param("productId") String productId, @Param("locationType") String locationType,
                          @Param("locationId") String locationId);

    /** 상품별 판매 가능 재고 (어드민 재고 표시용) */
    @Query("select t.productId, sum(t.qty) from FactInventoryTransaction t " +
           "where t.locationType = '창고' and t.locationId = :warehouseId " +
           "and (t.statusCode is null or t.statusCode = '정상') group by t.productId")
    List<Object[]> sumSellableQtyByProduct(@Param("warehouseId") String warehouseId);

    /** 재고 스냅샷용: 기준일 다음날 0시 미만까지의 위치별 원장 합계 (모든 재고 상태 포함, 합계 0 이하는 제외) */
    @Query("select t.productId, t.locationType, t.locationId, sum(t.qty) from FactInventoryTransaction t " +
           "where t.txnDate < :before group by t.productId, t.locationType, t.locationId having sum(t.qty) > 0")
    List<Object[]> sumOnHandByLocationBefore(@Param("before") LocalDateTime before);

    boolean existsByProductId(String productId);

    // 참조 유형·ID·거래 유형으로 기존 거래 존재 여부 확인 (주문 취소 시 기존 출고 거래 확인)
    boolean existsByRefTypeAndRefIdAndTxnType(String refType, String refId, String txnType);

    /** 특정 주문·상품의 출고 원장 중복 기록 방지 */
    boolean existsByProductIdAndRefTypeAndRefIdAndTxnType(
            String productId, String refType, String refId, String txnType);
}
