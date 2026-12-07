package com.themountain.api.controller;

import com.themountain.api.dto.hr.HistSalaryIncreaseRateResponse;
import com.themountain.api.dto.hr.HistSalaryRequest;
import com.themountain.api.dto.hr.HistSalaryResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** HistSalary API. Controller는 HTTP 요청/응답만 담당한다. */
@RestController
@RequestMapping("/api/hist-salary")
@RequiredArgsConstructor
public class HistSalaryController {
    private final HrDataService service;

    @GetMapping
    public Page<HistSalaryResponse> list(Pageable pageable) {
        return service.listSalaryHistory(pageable);
    }

    @GetMapping("/increase-rate")
    public HistSalaryIncreaseRateResponse increaseRate(@RequestParam String employeeId, @RequestParam String salaryType,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate effectiveDate, @RequestParam BigDecimal annualSalary) {
        return service.calcSalaryIncreaseRate(employeeId, salaryType, effectiveDate, annualSalary);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistSalaryResponse> get(@PathVariable Long id) {
        return service.getSalaryHistory(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public HistSalaryResponse create(@Valid @RequestBody HistSalaryRequest request) {
        return service.createSalaryHistory(request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteSalaryHistory(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
