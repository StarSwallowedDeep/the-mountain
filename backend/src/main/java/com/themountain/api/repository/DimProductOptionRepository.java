package com.themountain.api.repository;

import com.themountain.api.entity.DimProductOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DimProductOptionRepository
        extends JpaRepository<DimProductOption, Long> {

    // 상품 마스터에 속한 전체 옵션 조회
    List<DimProductOption> findByMasterProductId(String masterProductId);

    // 기존 SKU ID로 옵션 조회
    Optional<DimProductOption> findBySkuProductId(String skuProductId);

    // 동일 색상·사이즈 옵션 존재 여부
    boolean existsByMasterProductIdAndColorAndSize(
            String masterProductId,
            String color,
            String size
    );
}
