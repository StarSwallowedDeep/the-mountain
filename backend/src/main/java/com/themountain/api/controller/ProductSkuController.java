package com.themountain.api.controller;

import com.themountain.api.dto.product.DimProductOptionResponse;
import com.themountain.api.dto.product.ProductSkuCreateRequest;
import com.themountain.api.service.ProductSkuService;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-skus")
@RequiredArgsConstructor
public class ProductSkuController {

    private final ProductSkuService productSkuService;

    @PostMapping("/{masterProductId}")
    @ResponseStatus(HttpStatus.CREATED)
    public List<DimProductOptionResponse> createSkus(
            @PathVariable String masterProductId,
            @Valid @RequestBody ProductSkuCreateRequest request
    ) {
        return productSkuService.createSkus(
                masterProductId,
                request.getColors(),
                request.getSizes()
        ).stream().map(DimProductOptionResponse::from).toList();
    }

}
