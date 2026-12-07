package com.themountain.api.controller;

import com.themountain.api.dto.system.SysAgentQueryLogRequest;
import com.themountain.api.dto.system.SysAgentQueryLogResponse;
import com.themountain.api.service.SysAgentQueryLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: J. AI Agent / RBAC
 * 테이블: sys_agent_query_log
 */

@RestController
@RequestMapping("/api/sys-agent-query-log")
@RequiredArgsConstructor
public class SysAgentQueryLogController {

    private final SysAgentQueryLogService service;

    @GetMapping
    public Page<SysAgentQueryLogResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SysAgentQueryLogResponse> get(@PathVariable Long id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public SysAgentQueryLogResponse create(@Valid @RequestBody SysAgentQueryLogRequest request) {
        return service.create(request);
    }

}
