package com.themountain.api.controller;

import com.themountain.api.dto.system.SysAgentResponseRuleRequest;
import com.themountain.api.dto.system.SysAgentResponseRuleResponse;
import com.themountain.api.service.SysAgentResponseRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: J. AI Agent / RBAC
 * 테이블: sys_agent_response_rule
 */
@RestController
@RequestMapping("/api/sys-agent-response-rule")
@RequiredArgsConstructor
public class SysAgentResponseRuleController {
    private final SysAgentResponseRuleService service;

    @GetMapping
    public Page<SysAgentResponseRuleResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SysAgentResponseRuleResponse> get(@PathVariable String id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public SysAgentResponseRuleResponse create(@Valid @RequestBody SysAgentResponseRuleRequest request) {
        return service.create(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
