package com.themountain.api.repository;

import com.themountain.api.entity.DimCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface DimCategoryRepository extends JpaRepository<DimCategory, Long> {
    boolean existsByParentCategoryId(Long parentCategoryId);

    /** 대분류 아래 중분류 목록(이벤트 대상 카테고리에 하위 카테고리를 포함할 때 쓴다). */
    List<DimCategory> findByParentCategoryId(Long parentCategoryId);

    /** 초기 데이터 구성 시 상위 카테고리를 이름으로 찾는다. */
    Optional<DimCategory> findFirstByCategoryName(String categoryName);
}
