package com.themountain.api.repository;

import com.themountain.api.entity.MartFactoryPerformance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MartFactoryPerformanceRepository extends JpaRepository<MartFactoryPerformance, Long> {

    @Modifying
    @Query("DELETE FROM MartFactoryPerformance m WHERE m.yearMonth = :yearMonth")
    void deleteByYearMonth(@Param("yearMonth") String yearMonth);

    /**
     * 주문일이 그 달(fromDate 이상, toDate 미만)인 생산 주문(취소 제외)을 공장별로 모은다.
     * 열: 공장ID, 주문 수량 합계(계획), 완료된 LOT 수량 합계(실적), 완료된 LOT 의 불량 수량 합계.
     */
    @Query(value = "SELECT o.factory_id, SUM(o.order_qty), COALESCE(SUM(q.done_qty), 0), COALESCE(SUM(q.defect_qty), 0) "
            + "FROM fact_production_order o "
            + "LEFT JOIN (SELECT l.prod_order_id AS prod_order_id, "
            + "                  SUM(l.lot_qty) AS done_qty, "
            + "                  SUM(COALESCE(d.defect_qty, 0)) AS defect_qty "
            + "           FROM fact_production_lot l "
            + "           LEFT JOIN (SELECT lot_id, SUM(defect_qty) AS defect_qty FROM fact_production_defect GROUP BY lot_id) d "
            + "                  ON d.lot_id = l.lot_id "
            + "           WHERE l.end_date IS NOT NULL "
            + "           GROUP BY l.prod_order_id) q ON q.prod_order_id = o.prod_order_id "
            + "WHERE o.order_date >= :fromDate AND o.order_date < :toDate AND o.status <> :canceledStatus "
            + "GROUP BY o.factory_id", nativeQuery = true)
    List<Object[]> aggregateByFactory(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate,
                                      @Param("canceledStatus") String canceledStatus);
}
