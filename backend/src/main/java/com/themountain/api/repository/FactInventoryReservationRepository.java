package com.themountain.api.repository;

import com.themountain.api.entity.FactInventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FactInventoryReservationRepository extends JpaRepository<FactInventoryReservation, Long> {

    /** 한 창고의 활성 예약 수량 */
    @Query("select coalesce(sum(r.qty), 0) from FactInventoryReservation r " +
           "where r.productId = :productId and r.warehouseId = :warehouseId and r.status = 'ACTIVE'")
    Long sumActiveQtyByProductAndWarehouse(@Param("productId") String productId, @Param("warehouseId") String warehouseId);

    /** 판매용 창고들의 활성 예약 수량(창고 구분이 없는 옛 예약 포함) */
    @Query("select coalesce(sum(r.qty), 0) from FactInventoryReservation r " +
           "where r.productId = :productId and r.status = 'ACTIVE' " +
           "and (r.warehouseId is null or r.warehouseId in :warehouseIds)")
    Long sumActiveQtyInWarehouses(@Param("productId") String productId, @Param("warehouseIds") List<String> warehouseIds);

    /** 상품별 활성 예약 수량 [productId, qty] (판매용 창고 + 창고 구분 없는 옛 예약) */
    @Query("select r.productId, coalesce(sum(r.qty), 0) from FactInventoryReservation r " +
           "where r.status = 'ACTIVE' and (r.warehouseId is null or r.warehouseId in :warehouseIds) group by r.productId")
    List<Object[]> sumActiveQtyGroupByProductInWarehouses(@Param("warehouseIds") List<String> warehouseIds);

    List<FactInventoryReservation> findByOrderIdAndStatus(String orderId, String status);

    Optional<FactInventoryReservation> findByOrderIdAndProductIdAndStatus(
            String orderId, String productId, String status);
}
