package com.themountain.api.config;

import com.themountain.api.exception.ReferenceInUseException;
import com.themountain.api.exception.ReferenceInUseException.Usage;
import com.themountain.api.service.support.ReferenceUsageService;
import jakarta.persistence.metamodel.EntityType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 삭제 요청이 다른 데이터가 쓰고 있는 항목을 지우려는 것이면, 사용 내역과 함께 409로 돌려보낸다.
 * 화면이 사용자에게 한 번 더 확인한 뒤 {@code ?force=true} 로 다시 요청하면 그대로 통과시킨다.
 * <p>
 * 대상은 {@code DELETE /api/{리소스}/{id}} 형태이며, 리소스 이름은 테이블 이름의 '_' 를 '-' 로 바꾼 것이다.
 * 이름이 다른 일부 경로는 {@link #SPECIAL_PATHS} 로 테이블에 연결한다.
 * </p>
 */
@Component
@RequiredArgsConstructor
public class ReferenceDeleteGuardInterceptor implements HandlerInterceptor {
    private static final Pattern STANDARD_PATH = Pattern.compile("^/api/([a-z0-9-]+)/([^/]+)$");

    /** 경로가 표준 규칙과 다른 삭제 API → 테이블 이름. (경로 정규식은 id 를 첫 번째 그룹으로 잡는다.) */
    private static final Map<Pattern, String> SPECIAL_PATHS = Map.of(
            Pattern.compile("^/api/product-masters/([^/]+)$"), "dim_product_master",
            Pattern.compile("^/api/product-options/([^/]+)$"), "dim_product_option",
            Pattern.compile("^/api/promotions/([^/]+)$"), "dim_promotion",
            Pattern.compile("^/api/admin/hr/jobs/([^/]+)$"), "dim_job",
            Pattern.compile("^/api/admin/hr/organizations/([^/]+)$"), "dim_organization",
            Pattern.compile("^/api/admin/hr/positions/([^/]+)$"), "dim_position",
            Pattern.compile("^/api/admin/hr/leave-policies/([^/]+)$"), "dim_leave_policy",
            Pattern.compile("^/api/admin/hr/recruit-channels/([^/]+)$"), "dim_recruit_channel",
            Pattern.compile("^/api/admin/hr/termination-reasons/([^/]+)$"), "dim_termination_reason"
    );

    private final ReferenceUsageService usageService;

    /** 거래·이력이 하나라도 있으면 force 로도 지울 수 없는 마스터(지우면 참조 무결성이 깨진다). */
    private static final Set<String> BLOCKED_WHEN_USED = Set.of(
            "dim_supplier", "dim_warehouse", "dim_store", "dim_factory", "dim_sales_org",
            "dim_cost_center", "dim_fixed_asset", "dim_channel", "dim_organization", "dim_job",
            "dim_position", "dim_leave_policy", "dim_recruit_channel", "dim_termination_reason",
            "dim_coupon", "dim_campaign", "dim_account", "dim_material"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!"DELETE".equals(request.getMethod())) return true;
        boolean force = "true".equalsIgnoreCase(request.getParameter("force"));

        Target target = resolve(request.getRequestURI());
        if (target == null) return true;
        if (force && !BLOCKED_WHEN_USED.contains(target.table())) return true;

        Optional<EntityType<?>> entity = usageService.findEntityByTable(target.table());
        if (entity.isEmpty()) return true;

        Optional<Object> id = usageService.convertId(entity.get(), target.rawId());
        if (id.isEmpty() || !usageService.exists(entity.get(), id.get())) return true;

        List<Usage> usages = usageService.findUsages(entity.get(), id.get());
        if (usages.isEmpty()) return true;

        if (BLOCKED_WHEN_USED.contains(target.table())) {
            throw new ReferenceInUseException("이력이 있어 삭제할 수 없는 항목입니다.", usages, true);
        }
        if (force) return true;
        throw new ReferenceInUseException("다른 데이터에서 사용 중인 항목입니다.", usages);
    }

    private Target resolve(String uri) {
        for (Map.Entry<Pattern, String> special : SPECIAL_PATHS.entrySet()) {
            Matcher m = special.getKey().matcher(uri);
            if (m.matches()) return new Target(special.getValue(), m.group(1));
        }
        Matcher m = STANDARD_PATH.matcher(uri);
        if (m.matches()) return new Target(m.group(1).replace('-', '_'), m.group(2));
        return null;
    }

    private record Target(String table, String rawId) {
    }
}
