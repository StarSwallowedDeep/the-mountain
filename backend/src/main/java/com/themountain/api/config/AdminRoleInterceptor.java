package com.themountain.api.config;

import com.themountain.api.auth.AccountRole;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.List;

/**
 * 어드민 화면(admin/src/api/client.js checkRolePermission)과 같은 역할 규칙을 서버에서 강제한다.
 * 유효한 직원 토큰(JwtFilter가 ROLE_* 권한을 부여한 요청)에만 적용하며, 토큰이 없거나 고객 토큰이면 건드리지 않는다.
 */
@Component
public class AdminRoleInterceptor implements HandlerInterceptor {

    private static final String API_PREFIX = "/api";
    private static final String EMPLOYEE_ADMIN_PATH = "/admin/employees";
    private static final String AUTH_PATH = "/auth/";
    private static final List<String> SELF_SERVICE_PATHS = List.of(
            "/fact-attendance/check-in", "/fact-attendance/check-out", "/admin/groupware/approvals", "/fact-schedule");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        String method = request.getMethod();
        if (HttpMethod.GET.matches(method) || HttpMethod.HEAD.matches(method) || HttpMethod.OPTIONS.matches(method)) return true;

        String role = currentRole();
        if (role == null || AccountRole.SUPER_ADMIN.equals(role)) return true;

        String path = request.getRequestURI();
        if (path.startsWith(API_PREFIX)) path = path.substring(API_PREFIX.length());
        if (path.startsWith(AUTH_PATH)) return true;
        if (SELF_SERVICE_PATHS.stream().anyMatch(path::startsWith)) return true;

        String denied = null;
        if (AccountRole.STAFF.equals(role)) {
            denied = "일반 직원은 조회만 가능합니다.";
        } else if (AccountRole.MANAGER.equals(role)) {
            if (!HttpMethod.POST.matches(method)) denied = "부서관리자는 수정·삭제 권한이 없습니다.";
            else if (path.startsWith(EMPLOYEE_ADMIN_PATH)) denied = "직원 정보 생성은 슈퍼관리자만 가능합니다.";
        }
        if (denied == null) return true;

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"" + denied + "\"}");
        return false;
    }

    private static String currentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        for (GrantedAuthority authority : auth.getAuthorities()) {
            String name = authority.getAuthority();
            if (name != null && name.startsWith("ROLE_") && AccountRole.ALL.contains(name.substring(5))) return name.substring(5);
        }
        return null;
    }
}
