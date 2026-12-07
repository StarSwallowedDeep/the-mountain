package com.themountain.api.controller;

import com.themountain.api.dto.hr.LeaveBalanceResponse;
import com.themountain.api.service.LeaveBalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/hr/leave-balance")
@RequiredArgsConstructor
public class AdminLeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    // asOf를 생략하면 오늘 기준
    @GetMapping("/{employeeId}")
    public ResponseEntity<LeaveBalanceResponse> getBalance(
            @PathVariable String employeeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOf
    ) {
        return ResponseEntity.ok(
                leaveBalanceService.getBalance(employeeId, asOf != null ? asOf : LocalDate.now())
        );
    }
}