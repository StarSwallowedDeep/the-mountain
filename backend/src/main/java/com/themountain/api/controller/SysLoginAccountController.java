package com.themountain.api.controller;

import com.themountain.api.dto.system.SysLoginAccountResponse;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.service.SysLoginAccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: T. 인증/계정
 * 테이블: sys_login_account
 */
@RestController
@RequestMapping("/api/sys-login-account")
@RequiredArgsConstructor
public class SysLoginAccountController {

    private final SysLoginAccountService service;

    @GetMapping
    public Page<SysLoginAccountResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    /** 휴면 직원 계정 해제(슈퍼관리자 전용) — 어드민 로그인 계정 화면의 '휴면 해제' 버튼 */
    @PostMapping("/{id}/reactivate")
    public SysLoginAccountResponse reactivate(@PathVariable String id,
                                              @RequestHeader("Authorization") String authHeader) {
        if (!authHeader.startsWith("Bearer ")) {
            throw BusinessRuleException.unauthorized("인증이 필요합니다.");
        }
        return service.reactivateEmployee(id, authHeader.substring(7));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SysLoginAccountResponse> get(@PathVariable String id) {
        return service.get(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
