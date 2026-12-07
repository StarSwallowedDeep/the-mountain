package com.themountain.api.service;

import com.themountain.api.auth.AccountRole;
import com.themountain.api.auth.JwtUtil;
import com.themountain.api.dto.system.SysLoginAccountResponse;
import com.themountain.api.entity.SysLoginAccount;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.SysLoginAccountRepository;
import com.themountain.api.service.support.AbstractJpaDtoReadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 로그인 계정 조회 전용. 비밀번호 해시는 응답에 노출하지 않는다.
 * 계정 생성은 회원가입(AuthService)과 직원 등록(AdminService)에서만 수행한다.
 * 어드민 화면의 수정은 제거했다(직원 역할 변경은 직원 화면에서 한다).
 */
@Slf4j
@Service
public class SysLoginAccountService extends AbstractJpaDtoReadService<SysLoginAccount, String, SysLoginAccountResponse> {

    private final SysLoginAccountRepository accountRepository;
    private final JwtUtil jwtUtil;

    public SysLoginAccountService(SysLoginAccountRepository repository, JwtUtil jwtUtil) {
        super(repository, SysLoginAccountResponse::from);
        this.accountRepository = repository;
        this.jwtUtil = jwtUtil;
    }

    /** 휴면 직원 계정 해제. 슈퍼관리자만 가능하다. 바로 다시 휴면되지 않도록 마지막 로그인을 지금으로 맞춘다. */
    @Transactional
    public SysLoginAccountResponse reactivateEmployee(String accountId, String token) {
        if (!jwtUtil.validateToken(token)) {
            throw BusinessRuleException.unauthorized("유효하지 않은 토큰입니다.");
        }
        SysLoginAccount caller = accountRepository.findById(jwtUtil.getAccountIdFromToken(token))
                .orElseThrow(() -> BusinessRuleException.unauthorized("계정을 찾을 수 없습니다."));
        if (!"직원".equals(caller.getAccountType()) || !AccountRole.SUPER_ADMIN.equals(caller.getRole())) {
            throw BusinessRuleException.forbidden("슈퍼관리자만 접근할 수 있습니다.");
        }
        SysLoginAccount target = accountRepository.findById(accountId)
                .orElseThrow(() -> BusinessRuleException.notFound("계정을 찾을 수 없습니다."));
        if (!"직원".equals(target.getAccountType()) || !"휴면".equals(target.getStatus())) {
            throw BusinessRuleException.badRequest("휴면 상태가 아닙니다.");
        }
        LocalDateTime now = LocalDateTime.now();
        target.setStatus("활성");
        target.setLastLoginAt(now);
        target.setUpdatedAt(now);
        accountRepository.save(target);
        log.info("[Dormancy] 직원 계정 휴면 해제 - 계정 {} (처리자 {})", accountId, caller.getAccountId());
        return SysLoginAccountResponse.from(target);
    }
}