package com.themountain.api.controller;


import com.themountain.api.dto.hr.AttendanceCheckRequest;
import com.themountain.api.dto.hr.FactAttendanceRequest;
import com.themountain.api.dto.hr.FactAttendanceResponse;
import com.themountain.api.service.HrDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/** 근태 API. 출퇴근 계산과 저장은 HrDataService가 담당한다. */
@RestController
@RequestMapping("/api/fact-attendance")
@RequiredArgsConstructor
public class FactAttendanceController {
    private final HrDataService service;

    @GetMapping
    public Page<FactAttendanceResponse> list(@RequestParam(required = false) String employeeId, Pageable pageable) {
        return service.listAttendance(employeeId, pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FactAttendanceResponse> get(@PathVariable Long id) {
        return service.getAttendance(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public FactAttendanceResponse create(@Valid @RequestBody FactAttendanceRequest request) {
        return service.createAttendance(request);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FactAttendanceResponse> update(@PathVariable Long id, @Valid @RequestBody FactAttendanceRequest request) {
        return service.updateAttendance(id, request).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!service.deleteAttendance(id)) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/check-in")
    public ResponseEntity<?> checkIn(@Valid @RequestBody AttendanceCheckRequest request) {
        return ResponseEntity.ok(service.checkIn(request.getEmployeeId()));
    }

    @PostMapping("/check-out")
    public ResponseEntity<?> checkOut(@Valid @RequestBody AttendanceCheckRequest request) {
        return ResponseEntity.ok(service.checkOut(request.getEmployeeId()));
    }
}
