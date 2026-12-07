package com.themountain.api.controller;

import com.themountain.api.auth.JwtAuthHelper;
import com.themountain.api.dto.groupware.FactScheduleRequest;
import com.themountain.api.dto.groupware.FactScheduleResponse;
import com.themountain.api.service.GroupwareScheduleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** 그룹웨어 일정 API. 월별 조회와 기존 CRUD 경로를 유지한다. */
@RestController
@RequestMapping("/api/fact-schedule")
@RequiredArgsConstructor
public class FactScheduleController {
    private final GroupwareScheduleService service;
    private final JwtAuthHelper jwtAuthHelper;

    @GetMapping
    public Page<FactScheduleResponse> list(Pageable pageable) { return service.list(pageable); }

    @GetMapping("/monthly")
    public List<FactScheduleResponse> monthly(@RequestParam int year, @RequestParam int month) {
        return service.monthly(year, month);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactScheduleResponse> get(@PathVariable Long id) {
        return service.get(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactScheduleResponse create(@Valid @RequestBody FactScheduleRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return service.create(request, jwtAuthHelper.requireEmployeeId(authHeader));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FactScheduleResponse> update(@PathVariable Long id, @Valid @RequestBody FactScheduleRequest request,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return service.update(id, request, jwtAuthHelper.requireEmployeeId(authHeader)).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        return service.delete(id, jwtAuthHelper.requireEmployeeId(authHeader)) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
