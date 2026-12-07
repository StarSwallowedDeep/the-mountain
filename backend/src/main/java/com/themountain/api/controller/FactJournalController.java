package com.themountain.api.controller;

import com.themountain.api.controller.support.ControllerResponseSupport;
import com.themountain.api.dto.finance.FactJournalRequest;
import com.themountain.api.dto.finance.FactJournalResponse;
import com.themountain.api.service.FactJournalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 도메인: S. 재무/회계
 * 테이블: fact_journal
 */
@RestController
@RequestMapping("/api/fact-journal")
@RequiredArgsConstructor
public class FactJournalController {
    private final FactJournalService service;

    @GetMapping
    public Page<FactJournalResponse> list(Pageable pageable) {
        return service.list(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactJournalResponse> get(@PathVariable String id) {
        return service.get(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactJournalResponse create(@Valid @RequestBody FactJournalRequest request) {
        return service.create(request);
    }

    /** 차변 합계 = 대변 합계일 때만 전표를 확정한다. */
    @PostMapping("/{journalId}/confirm")
    public FactJournalResponse confirm(@PathVariable String journalId) {
        return service.confirm(journalId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return ControllerResponseSupport.deleteIfExists(
                () -> service.existsById(id),
                () -> service.deleteById(id)
        );
    }
}
