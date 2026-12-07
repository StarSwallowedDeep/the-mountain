package com.themountain.api.repository;

import com.themountain.api.entity.DimProduct;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Collection;
import java.util.List;

@Repository
public interface DimProductRepository extends JpaRepository<DimProduct, String> {

    /** 재고 차감·상태 변경 시 동시 주문 보호를 위한 행 잠금 (SELECT ... FOR UPDATE) */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from DimProduct p where p.productId = :productId")
    Optional<DimProduct> findByIdForUpdate(@Param("productId") String productId);

    /** 스타일 브랜드 변경을 같은 스타일 코드의 SKU에 일괄 반영한다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE DimProduct p SET p.brandId = :brandId, p.updatedAt = :now WHERE p.styleCode = :styleCode AND p.brandId <> :brandId")
    int updateBrandIdByStyleCode(@Param("styleCode") String styleCode, @Param("brandId") Long brandId, @Param("now") LocalDateTime now);

    /** 스타일 카테고리 변경을 같은 스타일 코드의 SKU에 일괄 반영한다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE DimProduct p SET p.season = :season, p.updatedAt = :now WHERE p.styleCode = :styleCode AND p.season <> :season")
    int updateSeasonByStyleCode(@Param("styleCode") String styleCode, @Param("season") String season, @Param("now") LocalDateTime now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE DimProduct p SET p.categoryId = :categoryId, p.updatedAt = :now WHERE p.styleCode = :styleCode AND p.categoryId <> :categoryId")
    int updateCategoryIdByStyleCode(@Param("styleCode") String styleCode, @Param("categoryId") Long categoryId, @Param("now") LocalDateTime now);

    /** 카테고리들에 속한 SKU ID 목록 */
    @Query("select p.productId from DimProduct p where p.categoryId in :categoryIds")
    List<String> findProductIdsByCategoryIds(@Param("categoryIds") Collection<Long> categoryIds);

    /** 상품 마스터 ID들에 속한 SKU(같은 스타일 코드) ID 목록 */
    @Query("select p.productId from DimProduct p where p.styleCode in " +
           "(select m.styleCode from DimProductMaster m where m.masterProductId in :masterProductIds)")
    List<String> findProductIdsByMasterProductIds(@Param("masterProductIds") Collection<String> masterProductIds);
}
