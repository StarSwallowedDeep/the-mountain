package com.themountain.api.service.support;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 목록 조회 요청(GET /api/{리소스}?q=&from=&to=&status=&eq.열이름=&leafOnly=&isNull.열이름=true&excludeId=)의 검색어·기간·상태·일치 필터를 현재 요청 스레드에 담아 둔다.
 * {@link SearchableJpaRepository#findAll}이 읽어서 같은 리소스의 목록에만 적용하고, 요청이 끝나면 인터셉터가 비운다.
 */
public final class ListQueryContext {

    /** filters: eq.{문자 열 이름}=값 인 일치 필터(예: eq.useYn=Y). 없으면 빈 맵. leafOnly: 하위 카테고리가 없는 카테고리만(dim-category 전용). isNull: 그 열이 NULL 인 행만. excludeId: 기본키가 이 값인 행 제외. */
    public record Query(String resource, String keyword, LocalDate from, LocalDate to, String status, Map<String, String> filters,
                       boolean leafOnly, List<String> isNull, String excludeId) {}

    private static final ThreadLocal<Query> HOLDER = new ThreadLocal<>();

    private ListQueryContext() {}

    public static void set(Query query) {
        HOLDER.set(query);
    }

    public static Query get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
