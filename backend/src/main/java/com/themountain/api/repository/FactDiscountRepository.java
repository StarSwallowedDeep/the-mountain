package com.themountain.api.repository;

import com.themountain.api.entity.FactDiscount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FactDiscountRepository extends JpaRepository<FactDiscount, Long> {

    List<FactDiscount> findByOrderItemSeq(Long orderItemSeq);

    List<FactDiscount> findByOrderItemSeqInAndDiscountType(
            List<Long> orderItemSeqs,
            String discountType
    );

    // 주문 품목별·유형별 할인 합계 [orderItemSeq, discountType, SUM(discountAmount)]
    @Query("SELECT d.orderItemSeq, d.discountType, SUM(d.discountAmount) FROM FactDiscount d " +
           "WHERE d.orderItemSeq IN :orderItemSeqs AND d.discountType IN :discountTypes " +
           "GROUP BY d.orderItemSeq, d.discountType")
    List<Object[]> sumByOrderItemSeqInAndTypes(@Param("orderItemSeqs") List<Long> orderItemSeqs,
                                               @Param("discountTypes") List<String> discountTypes);
}
