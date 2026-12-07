package com.themountain.api.auth;

import com.themountain.api.entity.SysLoginAccount;
import com.themountain.api.repository.SysLoginAccountRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final SysLoginAccountRepository loginAccountRepo;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtUtil.validateToken(token)) {
                String accountId = jwtUtil.getAccountIdFromToken(token);
                SysLoginAccount account = loginAccountRepo.findById(accountId).orElse(null);

                // 계정이 없거나 활성 상태가 아니면 기존 JWT도 즉시 사용할 수 없도록 차단
                if (account == null || !"활성".equals(account.getStatus())) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"message\":\"비활성화된 계정입니다. 다시 로그인해주세요.\"}");
                    return;
                }

                // 고객 계정에는 관리자 권한을 부여하지 않는다. 직원 계정의 DB 역할만 권한으로 사용한다.
                String employeeRole = account.getRole();
                if (employeeRole == null || employeeRole.isBlank()) {
                    employeeRole = "STAFF";
                }
                List<SimpleGrantedAuthority> authorities = "직원".equals(account.getAccountType())
                        ? List.of(new SimpleGrantedAuthority("ROLE_" + employeeRole))
                        : List.of();

                UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(accountId, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        filterChain.doFilter(request, response);
    }
}
