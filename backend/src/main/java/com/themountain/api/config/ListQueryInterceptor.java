package com.themountain.api.config;

import com.themountain.api.service.support.ListQueryContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * GET /api/{리소스} 목록 요청의 검색어(q)·기간(from, to)을 {@link ListQueryContext}에 담는다.
 * 실제 적용은 리포지토리({@code SearchableJpaRepository})가 하고, 요청이 끝나면 여기서 비운다.
 */
@Component
public class ListQueryInterceptor implements HandlerInterceptor {

    private static final Pattern LIST_PATH = Pattern.compile("^/api/([a-z0-9/-]+?)/?$");

    // /api/{리소스} 가 아닌 어드민 전용 목록 경로 → 같은 테이블의 리소스 이름
    private static final Map<String, String> ADMIN_LIST_ALIASES = Map.ofEntries(
            Map.entry("admin/hr/jobs", "dim-job"),
            Map.entry("admin/hr/leave-policies", "dim-leave-policy"),
            Map.entry("admin/hr/organizations", "dim-organization"),
            Map.entry("admin/hr/positions", "dim-position"),
            Map.entry("admin/hr/recruit-channels", "dim-recruit-channel"),
            Map.entry("admin/hr/termination-reasons", "dim-termination-reason"),
            Map.entry("admin/crm/reviews", "fact-review"),
            Map.entry("admin/crm/inquiries", "fact-cs-inquiry"),
            Map.entry("admin/returns", "fact-return"),
            Map.entry("admin/exchanges", "fact-exchange"),
            Map.entry("promotions/page", "dim-promotion"),
            Map.entry("admin/employees/page", "dim-employee"),
            Map.entry("product-masters/page", "dim-product-master"));
    private static final int MAX_KEYWORD_LENGTH = 100;
    private static final int MAX_FILTERS = 5;
    private static final String FILTER_PREFIX = "eq.";
    private static final String IS_NULL_PREFIX = "isNull.";
    private static final int MAX_IS_NULL = 3;
    private static final int MAX_EXCLUDE_ID_LENGTH = 100;
    private static final Pattern FILTER_COLUMN = Pattern.compile("[A-Za-z][A-Za-z0-9]{0,40}");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) return true;
        Matcher matcher = LIST_PATH.matcher(request.getRequestURI());
        if (!matcher.matches()) return true;

        String keyword = request.getParameter("q");
        if (keyword != null && keyword.length() > MAX_KEYWORD_LENGTH) keyword = keyword.substring(0, MAX_KEYWORD_LENGTH);
        LocalDate from = parseDate(request.getParameter("from"));
        LocalDate to = parseDate(request.getParameter("to"));
        String status = request.getParameter("status");
        if (status != null && status.isBlank()) status = null;
        Map<String, String> filters = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> param : request.getParameterMap().entrySet()) {
            String name = param.getKey();
            if (filters.size() >= MAX_FILTERS || !name.startsWith(FILTER_PREFIX)) continue;
            String column = name.substring(FILTER_PREFIX.length());
            String value = param.getValue().length == 0 ? null : param.getValue()[0];
            if (FILTER_COLUMN.matcher(column).matches() && value != null && !value.isBlank()) filters.put(column, value);
        }
        // isNull.{열}=true : 그 열이 NULL 인 행만(예: isNull.parentBrandId=true → 최상위 브랜드).
        List<String> isNull = new ArrayList<>();
        for (Map.Entry<String, String[]> param : request.getParameterMap().entrySet()) {
            String name = param.getKey();
            if (isNull.size() >= MAX_IS_NULL || !name.startsWith(IS_NULL_PREFIX)) continue;
            String column = name.substring(IS_NULL_PREFIX.length());
            String value = param.getValue().length == 0 ? null : param.getValue()[0];
            if (FILTER_COLUMN.matcher(column).matches() && "true".equalsIgnoreCase(value)) isNull.add(column);
        }
        // excludeId={기본키 값} : 그 PK 의 행 한 건을 목록에서 뺀다(수정 중인 자기 자신 제외용).
        String excludeId = request.getParameter("excludeId");
        if (excludeId != null && (excludeId.isBlank() || excludeId.length() > MAX_EXCLUDE_ID_LENGTH)) excludeId = null;
        boolean leafOnly = "true".equalsIgnoreCase(request.getParameter("leafOnly"));
        if ((keyword == null || keyword.isBlank()) && from == null && to == null && status == null && filters.isEmpty() && isNull.isEmpty() && excludeId == null && !leafOnly) return true;

        String path = matcher.group(1);
        String resource = ADMIN_LIST_ALIASES.getOrDefault(path, path);
        ListQueryContext.set(new ListQueryContext.Query(resource, keyword, from, to, status, filters, leafOnly, isNull, excludeId));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        ListQueryContext.clear();
    }

    private static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
