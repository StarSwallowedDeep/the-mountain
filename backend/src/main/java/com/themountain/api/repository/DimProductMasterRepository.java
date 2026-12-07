package com.themountain.api.repository;

import com.themountain.api.entity.DimProductMaster;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DimProductMasterRepository
        extends JpaRepository<DimProductMaster, String> {

    Optional<DimProductMaster> findByStyleCode(String styleCode);

    boolean existsByStyleCode(String styleCode);

    /** 스타일 브랜드 변경을 같은 스타일 코드의 마스터에 일괄 반영한다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE DimProductMaster m SET m.brandId = :brandId, m.updatedAt = :now WHERE m.styleCode = :styleCode AND m.brandId <> :brandId")
    int updateBrandIdByStyleCode(@Param("styleCode") String styleCode, @Param("brandId") Long brandId, @Param("now") LocalDateTime now);

    /** 스타일 카테고리 변경을 같은 스타일 코드의 마스터에 일괄 반영한다. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE DimProductMaster m SET m.season = :season, m.updatedAt = :now WHERE m.styleCode = :styleCode AND m.season <> :season")
    int updateSeasonByStyleCode(@Param("styleCode") String styleCode, @Param("season") String season, @Param("now") LocalDateTime now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE DimProductMaster m SET m.categoryId = :categoryId, m.updatedAt = :now WHERE m.styleCode = :styleCode AND m.categoryId <> :categoryId")
    int updateCategoryIdByStyleCode(@Param("styleCode") String styleCode, @Param("categoryId") Long categoryId, @Param("now") LocalDateTime now);

    List<DimProductMaster> findAllByOrderByCreatedAtDescMasterProductIdDesc(Pageable pageable);

    // 가장 최근에 등록된 상품의 시즌 조회
    @Query("SELECT m.season FROM DimProductMaster m ORDER BY m.createdAt DESC, m.masterProductId DESC")
    List<String> findLatestSeason(Pageable pageable);

    // 특정 시즌 상품을 최신순으로 조회
    List<DimProductMaster> findBySeasonOrderByCreatedAtDescMasterProductIdDesc(String season, Pageable pageable);

    @Query("""
        SELECT m FROM DimProductMaster m
        WHERE m.masterProductId IN (
            SELECT o.masterProductId FROM DimProductOption o
            WHERE o.skuProductId IN (
                SELECT i.productId FROM FactSalesOrderItem i
            )
        )
        ORDER BY (
            SELECT COALESCE(SUM(i.qty), 0)
            FROM FactSalesOrderItem i
            JOIN DimProductOption o ON i.productId = o.skuProductId
            WHERE o.masterProductId = m.masterProductId
        ) DESC, m.masterProductId ASC
    """)
    List<DimProductMaster> findBestSellers(Pageable pageable);
}
