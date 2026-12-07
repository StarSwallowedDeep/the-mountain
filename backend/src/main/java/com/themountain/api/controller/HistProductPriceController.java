package com.themountain.api.controller;

import com.themountain.api.dto.history.HistProductPriceRequest;
import com.themountain.api.dto.history.HistProductPriceResponse;
import com.themountain.api.service.HistProductPriceManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hist-product-price")
@RequiredArgsConstructor
public class HistProductPriceController {
    private final HistProductPriceManagementService service;

    /** 상품 마스터의 가격 이력 조회 */
    @GetMapping("/by-product/{masterProductId}")
    public List<HistProductPriceResponse> listByProduct(@PathVariable String masterProductId) {
        return service.listByProduct(masterProductId);
    }

    /** 신규 상품 가격 등록. 기존 가격과 기간이 겹치면 종료일을 자동 조정한다. */
    @PostMapping
    public ResponseEntity<HistProductPriceResponse> create(@Valid @RequestBody HistProductPriceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    /** 기존 가격 이력의 적용 종료일 수정 */
    @PutMapping("/{id}")
    public ResponseEntity<HistProductPriceResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody HistProductPriceRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    /** 가격 이력 삭제 */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
