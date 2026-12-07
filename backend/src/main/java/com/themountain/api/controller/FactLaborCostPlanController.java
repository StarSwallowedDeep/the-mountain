package com.themountain.api.controller;

import com.themountain.api.dto.hr.FactLaborCostPlanRequest;
import com.themountain.api.dto.hr.FactLaborCostPlanResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** FactLaborCostPlan API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/fact-labor-cost-plan")
@RequiredArgsConstructor
public class FactLaborCostPlanController {
    private final HrDataService service;

    @GetMapping
    public Page<FactLaborCostPlanResponse> list(Pageable pageable) {
        return service.listLaborCostPlans(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactLaborCostPlanResponse> get(@PathVariable Long id) {
        return service.getLaborCostPlan(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactLaborCostPlanResponse create(@Valid @RequestBody FactLaborCostPlanRequest request) {
        return service.createLaborCostPlan(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteLaborCostPlan(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
