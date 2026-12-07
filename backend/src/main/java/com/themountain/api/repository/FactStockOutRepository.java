package com.themountain.api.repository;

import com.themountain.api.entity.FactStockOut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface FactStockOutRepository extends JpaRepository<FactStockOut, Long> {

    boolean existsByOrderIdAndProductId(String orderId, String productId);

    /** 주문·상품의 가장 최근 출고(배송·교환 출고). 반품·취소 복구 창고를 정할 때 쓴다. */
    Optional<FactStockOut> findFirstByOrderIdAndProductIdAndWarehouseIdIsNotNullOrderByStockOutIdDesc(
            String orderId, String productId);
}
