package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactLeaveRequest;
import com.themountain.api.dto.hr.FactLeaveResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactLeave API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/fact-leave")
@RequiredArgsConstructor
public class FactLeaveController {
    private final HrDataService service;

    @GetMapping
    public Page<FactLeaveResponse> list(Pageable pageable) {
        return service.listLeave(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactLeaveResponse> get(@PathVariable Long id) {
        return service.getLeave(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactLeaveResponse create(@Valid @RequestBody FactLeaveRequest request) {
        return service.createLeave(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteLeave(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
