package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimProductSizeRequest;
import com.themountain.api.dto.masterdata.DimProductSizeResponse;
import com.themountain.api.service.ProductMasterDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dim-product-size")
@RequiredArgsConstructor
public class DimProductSizeController {
    private final ProductMasterDataService service;

    @GetMapping
    public Page<DimProductSizeResponse> list(Pageable pageable) {
        return service.listSizes(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DimProductSizeResponse> get(@PathVariable String id) {
        return service.getSize(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DimProductSizeResponse> create(@Valid @RequestBody DimProductSizeRequest request) {
        return ResponseEntity.ok(service.createSize(request));
    }

    // 사이즈 코드(SZ_유형_이름)에 유형과 이름이 들어 있어 바꿀 값이 없다 — 수정 API 없음, 바꾸려면 새로 등록
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.deleteSize(id);
        return ResponseEntity.noContent().build();
    }
}
