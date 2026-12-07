package com.themountain.api.repository;

import com.themountain.api.entity.DimEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DimEventRepository extends JpaRepository<DimEvent, Long> {
    Page<DimEvent> findByIsActive(String isActive, Pageable pageable);

    List<DimEvent> findByPromotionId(Long promotionId);

    /** 진행 중이거나 종료 직후(종료일이 기준일 이후)인 이벤트 — 새벽 재집계 대상 */
    List<DimEvent> findByStartDateLessThanEqualAndEndDateGreaterThanEqual(LocalDate startDate, LocalDate endDate);
}
