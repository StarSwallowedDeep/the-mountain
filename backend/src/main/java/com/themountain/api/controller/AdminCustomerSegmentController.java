package com.themountain.api.controller;

import com.themountain.api.dto.report.CustomerSegmentCalcResponse;
import com.themountain.api.service.CustomerSegmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/crm/customer-segment")
@RequiredArgsConstructor
public class AdminCustomerSegmentController {

    private final CustomerSegmentService segmentService;

    // 전체 활성 고객의 RFM 세그먼트를 다시 계산한다
    @PostMapping("/calculate")
    public ResponseEntity<CustomerSegmentCalcResponse> calculate() {
        return ResponseEntity.ok(segmentService.calculate());
    }
}