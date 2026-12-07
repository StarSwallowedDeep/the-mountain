package com.themountain.api.repository;

import com.themountain.api.entity.FactSales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FactSalesRepository extends JpaRepository<FactSales, Long> {

    boolean existsBySourceOrderItemSeq(Long sourceOrderItemSeq);

    boolean existsBySourceReturnId(Long sourceReturnId);

    // 반품 차감의 기준이 되는 원 판매 행(차감 행이 아닌 것)
    Optional<FactSales> findFirstBySourceOrderItemSeqAndSourceReturnIdIsNull(Long sourceOrderItemSeq);

    // 한 주문 품목의 순(net) 수량·매출액·원가·할인금액·쿠폰금액 = 원 판매 행 + 차감 행 합계(인덱스 0~4). 반품 차감이 원 판매를 넘지 않게 한다.
    @Query("SELECT COALESCE(SUM(s.qty), 0), COALESCE(SUM(s.salesAmount), 0), COALESCE(SUM(s.costAmount), 0), " +
           "COALESCE(SUM(s.discountAmount), 0), COALESCE(SUM(s.couponAmount), 0) " +
           "FROM FactSales s WHERE s.sourceOrderItemSeq = :orderItemSeq")
    List<Object[]> netByOrderItemSeq(@Param("orderItemSeq") Long orderItemSeq);

    // 이벤트 기간 상품·채널별 집계 [productId, channelId, 매출액, 수량]
    @Query("SELECT s.productId, s.channelId, SUM(s.salesAmount), SUM(s.qty) FROM FactSales s " +
           "WHERE s.saleDate >= :from AND s.saleDate <= :to " +
           "GROUP BY s.productId, s.channelId")
    List<Object[]> aggregateByProductAndChannelBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    // 매장별 일별 매출 집계 (storeId 있는 오프라인 매출). 거래 건수는 차감 행(qty<0)을 세지 않는다.
    @Query("SELECT s.storeId, s.saleDate, SUM(s.salesAmount), SUM(CASE WHEN s.qty > 0 THEN 1 ELSE 0 END) FROM FactSales s " +
           "WHERE s.storeId IS NOT NULL AND s.saleDate = :saleDate " +
           "GROUP BY s.storeId, s.saleDate")
    List<Object[]> aggregateByStoreAndDate(@Param("saleDate") LocalDate saleDate);

    // 채널별 월 매출 집계
    @Query("SELECT s.channelId, SUM(s.salesAmount) FROM FactSales s " +
           "WHERE YEAR(s.saleDate) = :year AND MONTH(s.saleDate) = :month " +
           "GROUP BY s.channelId")
    List<Object[]> aggregateByChannelAndYearMonth(@Param("year") int year, @Param("month") int month);
}
