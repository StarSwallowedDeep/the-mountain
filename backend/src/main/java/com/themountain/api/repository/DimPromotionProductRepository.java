package com.themountain.api.repository;

import com.themountain.api.entity.DimPromotionProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DimPromotionProductRepository
        extends JpaRepository<DimPromotionProduct, Long> {

    /**
     * 특정 프로모션에 등록된 상품 목록
     */
    List<DimPromotionProduct> findByPromotionIdOrderByCreatedAtDesc(
            Long promotionId
    );

    /**
     * 특정 프로모션에 특정 상품이 등록되어 있는지 확인
     */
    boolean existsByPromotionIdAndMasterProductId(
            Long promotionId,
            String masterProductId
    );

    /**
     * 프로모션과 상품 마스터 ID로 연결 정보 조회
     */
    Optional<DimPromotionProduct> findByPromotionIdAndMasterProductId(
            Long promotionId,
            String masterProductId
    );

    /**
     * 특정 상품이 등록된 프로모션 조회
     */
    List<DimPromotionProduct> findByMasterProductId(
            String masterProductId
    );
}
