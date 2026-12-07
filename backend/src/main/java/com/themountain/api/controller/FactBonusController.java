package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactBonusRequest;
import com.themountain.api.dto.hr.FactBonusResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactBonus API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/fact-bonus")
@RequiredArgsConstructor
public class FactBonusController {
    private final HrDataService service;

    @GetMapping
    public Page<FactBonusResponse> list(Pageable pageable) {
        return service.listBonuses(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactBonusResponse> get(@PathVariable Long id) {
        return service.getBonus(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactBonusResponse create(@Valid @RequestBody FactBonusRequest request) {
        return service.createBonus(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteBonus(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
