package com.themountain.api.repository;

import com.themountain.api.entity.MartSupplierPerformance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MartSupplierPerformanceRepository extends JpaRepository<MartSupplierPerformance, Long> {

    @Modifying
    @Query("DELETE FROM MartSupplierPerformance m WHERE m.yearMonth = :yearMonth")
    void deleteByYearMonth(@Param("yearMonth") String yearMonth);

    Page<MartSupplierPerformance> findByYearMonth(String yearMonth, Pageable pageable);

    /**
     * 입고월(fromDate 이상, toDate 미만)의 공급업체별 입고 집계.
     * 열: 공급업체ID, 입고 건수, 납기 예정일이 있는 입고 건수, 그중 납기 내(입고일 ≤ 납기 예정일) 건수, 평균 리드타임(입고일 − 발주일, 일).
     */
    @Query(value = "SELECT o.supplier_id, COUNT(*), "
            + "SUM(CASE WHEN o.expected_date IS NOT NULL THEN 1 ELSE 0 END), "
            + "SUM(CASE WHEN o.expected_date IS NOT NULL AND r.received_date <= o.expected_date THEN 1 ELSE 0 END), "
            + "AVG(DATEDIFF(r.received_date, o.order_date)) "
            + "FROM fact_purchase_receipt r JOIN fact_purchase_order o ON o.po_id = r.po_id "
            + "WHERE r.received_date >= :fromDate AND r.received_date < :toDate "
            + "GROUP BY o.supplier_id", nativeQuery = true)
    List<Object[]> aggregateReceiptsBySupplier(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

    /**
     * 그 달(fromDate 이상, toDate 미만)에 소재가 출고된 LOT 를 소재의 공급업체별로 모아 LOT 수량 합계와 불량 수량 합계를 낸다.
     * 한 LOT 에 여러 공급업체의 소재가 나가면 각 공급업체에 모두 잡히는 근사값이다. 열: 공급업체ID, LOT 수량 합계, 불량 수량 합계.
     */
    @Query(value = "SELECT s.supplier_id, SUM(l.lot_qty), COALESCE(SUM(d.defect_qty), 0) "
            + "FROM (SELECT DISTINCT m.supplier_id AS supplier_id, i.lot_id AS lot_id "
            + "      FROM fact_material_issue i JOIN dim_material m ON m.material_id = i.material_id "
            + "      WHERE i.issue_date >= :fromDate AND i.issue_date < :toDate) s "
            + "JOIN fact_production_lot l ON l.lot_id = s.lot_id "
            + "LEFT JOIN (SELECT lot_id, SUM(defect_qty) AS defect_qty FROM fact_production_defect GROUP BY lot_id) d "
            + "       ON d.lot_id = l.lot_id "
            + "GROUP BY s.supplier_id", nativeQuery = true)
    List<Object[]> aggregateDefectsBySupplier(@Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);
}
