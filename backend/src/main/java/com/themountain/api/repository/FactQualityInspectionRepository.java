package com.themountain.api.repository;

import com.themountain.api.entity.FactQualityInspection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FactQualityInspectionRepository extends JpaRepository<FactQualityInspection, Long> {
    boolean existsByLotId(String lotId);

    // 같은 LOT 의 가장 최근 검사(등록 순서 기준). 불량 등록 시 합격 수량과의 충돌 검사에 쓴다.
    Optional<FactQualityInspection> findFirstByLotIdOrderByInspectionIdDesc(String lotId);
}
