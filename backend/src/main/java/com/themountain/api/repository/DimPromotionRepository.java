package com.themountain.api.repository;

import com.themountain.api.entity.DimPromotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DimPromotionRepository
        extends JpaRepository<DimPromotion, Long> {

    /**
     * 전체 프로모션 최신 등록순 조회
     */
    List<DimPromotion> findAllByOrderByCreatedAtDesc();

    /**
     * 프로모션 이름 중복 확인
     */
    boolean existsByPromotionName(String promotionName);
}
