package com.themountain.api.controller;

import com.themountain.api.dto.masterdata.DimProductResponse;
import com.themountain.api.service.ImageUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 상품 이미지 업로드 API
 * POST /api/upload/product-image/{productId}
 * DELETE /api/upload/product-image/{productId}
 */
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class ImageUploadController {

    private final ImageUploadService service;

    @PostMapping("/product-image/{productId}")
    public DimProductResponse uploadProductImage(
            @PathVariable String productId,
            @RequestParam("file") MultipartFile file
    ) {
        return service.uploadProductImage(productId, file);
    }

    @DeleteMapping("/product-image/{productId}")
    public DimProductResponse deleteProductImage(@PathVariable String productId) {
        return service.deleteProductImage(productId);
    }
}
