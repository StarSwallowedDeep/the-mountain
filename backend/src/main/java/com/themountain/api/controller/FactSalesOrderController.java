package com.themountain.api.controller;

import com.themountain.api.dto.order.FactSalesOrderResponse;
import com.themountain.api.dto.order.UpdateOrderShippingRequest;
import com.themountain.api.service.OrderTransactionDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fact-sales-order")
@RequiredArgsConstructor
public class FactSalesOrderController {
    private final OrderTransactionDataService service;

    @GetMapping
    public Page<FactSalesOrderResponse> list(Pageable pageable) {
        return service.listOrders(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactSalesOrderResponse> get(@PathVariable String id) {
        return service.getOrder(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    /** 배송 시작 전 결제완료 주문의 배송/연락 정보만 변경한다. */
    @PutMapping("/{id}")
    public ResponseEntity<FactSalesOrderResponse> update(@PathVariable String id,
                                                          @Valid @RequestBody UpdateOrderShippingRequest request) {
        return service.updateShippingInfo(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
