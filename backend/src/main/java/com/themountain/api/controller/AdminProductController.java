package com.themountain.api.controller;


import com.themountain.api.dto.product.ChangeProductStatusRequest;
import com.themountain.api.service.AdminProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final AdminProductService productService;

    /** 상품 SKU 여러 개를 ID로 조회: /api/admin/products/by-ids?ids=a,b,c */
    @GetMapping("/by-ids")
    public ResponseEntity<?> getProductsByIds(@RequestParam List<String> ids) {
        return ResponseEntity.ok(productService.getProductsByIds(ids));
    }

    /** 판매 중단/재개: body {"statusCode": "단종" | "판매중"} */
    @PutMapping("/{productId}/status")
    public ResponseEntity<?> changeStatus(
            @PathVariable String productId,
            @Valid @RequestBody ChangeProductStatusRequest request) {
        return ResponseEntity.ok(productService.changeStatus(productId, request.getStatusCode()));
    }

}
