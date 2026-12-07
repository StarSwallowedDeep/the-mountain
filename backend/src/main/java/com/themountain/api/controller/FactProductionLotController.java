package com.themountain.api.controller;

import com.themountain.api.dto.production.FactProductionLotRequest;
import com.themountain.api.dto.production.FactProductionLotResponse;
import com.themountain.api.service.ProductionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-production-lot")
@RequiredArgsConstructor
public class FactProductionLotController {
    private final ProductionDataService service;

    @GetMapping
    public Page<FactProductionLotResponse> list(Pageable pageable, @RequestParam(required = false) Boolean completed) {
        return service.listLots(pageable, completed);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactProductionLotResponse> get(@PathVariable String id) {
        return service.getLot(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactProductionLotResponse create(@Valid @RequestBody FactProductionLotRequest request) {
        return service.createLot(request);
    }

    // 완료 처리: 완료일을 오늘 날짜로 기록한다
    @PostMapping("/{lotId}/complete")
    public FactProductionLotResponse complete(@PathVariable String lotId) {
        return service.completeLot(lotId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        return service.deleteLot(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
