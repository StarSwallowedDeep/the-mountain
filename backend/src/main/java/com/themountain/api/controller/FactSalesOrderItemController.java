package com.themountain.api.controller;

import com.themountain.api.dto.order.FactSalesOrderItemResponse;
import com.themountain.api.service.OrderTransactionDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-sales-order-item")
@RequiredArgsConstructor
public class FactSalesOrderItemController {
    private final OrderTransactionDataService service;

    @GetMapping
    public Page<FactSalesOrderItemResponse> list(Pageable pageable) {
        return service.listOrderItems(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactSalesOrderItemResponse> get(@PathVariable Long id) {
        return service.getOrderItem(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
