package com.themountain.api.controller;

import com.themountain.api.dto.product.DimProductOptionRequest;
import com.themountain.api.dto.product.DimProductOptionResponse;
import com.themountain.api.service.DimProductOptionService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-options")
@RequiredArgsConstructor
public class DimProductOptionController {

    private final DimProductOptionService optionService;

    // 상품 마스터의 옵션 목록 조회
    @GetMapping("/{masterProductId}")
    public List<DimProductOptionResponse> getOptions(
            @PathVariable String masterProductId
    ) {
        return optionService.getOptions(masterProductId).stream().map(DimProductOptionResponse::from).toList();
    }

    // 기존 SKU를 상품 마스터에 옵션으로 등록
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DimProductOptionResponse addOption(
            @Valid @RequestBody DimProductOptionRequest request
    ) {
        return DimProductOptionResponse.from(optionService.addOption(
                request.getMasterProductId(),
                request.getSkuProductId(),
                request.getColor(),
                request.getSize()
        ));
    }

    // 옵션 연결 삭제
    @DeleteMapping("/{optionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOption(
            @PathVariable Long optionId
    ) {
        optionService.deleteOption(optionId);
    }

}
