package com.themountain.api.controller;

import com.themountain.api.dto.store.FactStoreEmployeeScheduleResponse;
import com.themountain.api.dto.store.FactStoreEmployeeScheduleRequest;
import com.themountain.api.service.StoreOperationsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** 매장 운영 데이터 API. 기존 URL과 등록·조회·삭제 기능을 유지한다. */
@RestController
@RequestMapping("/api/fact-store-employee-schedule")
@RequiredArgsConstructor
public class FactStoreEmployeeScheduleController {
    private final StoreOperationsService service;

    @GetMapping
    public Page<FactStoreEmployeeScheduleResponse> list(Pageable pageable) {
        return service.listFactStoreEmployeeSchedule(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactStoreEmployeeScheduleResponse> get(@PathVariable Long id) {
        return service.getFactStoreEmployeeSchedule(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactStoreEmployeeScheduleResponse create(@Valid @RequestBody FactStoreEmployeeScheduleRequest request) {
        return service.createFactStoreEmployeeSchedule(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.deleteFactStoreEmployeeSchedule(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
