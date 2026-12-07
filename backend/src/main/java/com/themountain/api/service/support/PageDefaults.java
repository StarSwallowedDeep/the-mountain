package com.themountain.api.service.support;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * 파생 쿼리(findByXxx(.., Pageable))는 SearchableJpaRepository 의 기본 정렬을 거치지 않는다.
 * 그런 목록은 사용자가 정렬을 고르지 않았을 때 최신 등록순(createdAt 내림차순, 같으면 PK 내림차순)을 이 메서드로 적용한다.
 */
public final class PageDefaults {

    private PageDefaults() {}

    public static Pageable newestFirst(Pageable pageable, String idField) {
        if (pageable.isUnpaged() || pageable.getSort().isSorted()) return pageable;
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt", idField));
    }
}
