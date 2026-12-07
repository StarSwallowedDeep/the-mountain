package com.themountain.api.auth;

import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.SysLoginAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtAuthHelper {

    private final JwtUtil jwtUtil;
    private final SysLoginAccountRepository loginAccountRepository;

    /**
     * Authorization 헤더에서 customerId를 추출합니다.
     * 유효하지 않은 토큰이거나 계정이 없으면 null을 반환합니다.
     */
    public String extractCustomerId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) return null;
        String accountId = jwtUtil.getAccountIdFromToken(token);
        return loginAccountRepository.findById(accountId)
                .map(a -> a.getRefId())
                .orElse(null);
    }

    /** 로그인 고객 ID. 인증되지 않았으면 401(BusinessRuleException)을 던진다. */
    public String requireCustomerId(String authHeader) {
        String customerId = extractCustomerId(authHeader);
        if (customerId == null) throw BusinessRuleException.unauthorized("인증이 필요합니다.");
        return customerId;
    }

    /** 로그인 직원 ID. 인증되지 않았거나 직원 계정이 아니면 401(BusinessRuleException)을 던진다. */
    public String requireEmployeeId(String authHeader) {
        String employeeId = extractEmployeeId(authHeader);
        if (employeeId == null) throw BusinessRuleException.unauthorized("인증이 필요합니다.");
        return employeeId;
    }

    // 어드민용: employeeId 추출 (accountType = "직원"인 경우 refId = employeeId)
    public String extractEmployeeId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) return null;
        String accountId = jwtUtil.getAccountIdFromToken(token);
        return loginAccountRepository.findById(accountId)
                .filter(a -> "직원".equals(a.getAccountType()))
                .map(a -> a.getRefId())
                .orElse(null);
    }
}
