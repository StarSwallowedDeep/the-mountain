package com.themountain.api.admin;

import com.themountain.api.dto.admin.CreateEmployeeRequest;
import com.themountain.api.dto.admin.TerminateEmployeeRequest;
import com.themountain.api.dto.admin.UpdateEmployeeRequest;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 직원 계정 관리 API.
 * 오류 응답(400/401/403/404)은 AdminService가 던진 예외를 GlobalExceptionHandler가 변환한다.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // 직원 등록
    @PostMapping("/employees")
    public ResponseEntity<?> createEmployee(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody CreateEmployeeRequest req) {
        return ResponseEntity.ok(adminService.createEmployee(extractToken(authHeader), req));
    }

    // 직원 목록(페이지) 조회. 검색어·재직 상태·정렬·페이지 크기를 지원한다.
    @GetMapping("/employees/page")
    public ResponseEntity<?> listEmployeePage(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(adminService.listEmployeePage(extractToken(authHeader), pageable));
    }

    // 직원 상세정보 통합 조회
    @GetMapping("/employees/{employeeId}")
    public ResponseEntity<?> getEmployeeDetail(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String employeeId) {
        return ResponseEntity.ok(adminService.getEmployeeDetail(extractToken(authHeader), employeeId));
    }

    // 직원 정보 수정
    @PutMapping("/employees/{employeeId}")
    public ResponseEntity<?> updateEmployee(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String employeeId,
            @Valid @RequestBody UpdateEmployeeRequest req) {
        return ResponseEntity.ok(adminService.updateEmployee(extractToken(authHeader), employeeId, req));
    }

    // 직원 퇴사 처리
    @PostMapping("/employees/{employeeId}/termination")
    public ResponseEntity<?> terminateEmployee(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String employeeId,
            @Valid @RequestBody TerminateEmployeeRequest req) {
        return ResponseEntity.ok(adminService.terminateEmployee(extractToken(authHeader), employeeId, req));
    }

    // 직원 계정 완전 삭제
    @DeleteMapping("/employees/{employeeId}")
    public ResponseEntity<?> deleteEmployee(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable String employeeId) {
        adminService.deleteEmployee(extractToken(authHeader), employeeId);
        return ResponseEntity.ok(Map.of("message", "직원 계정이 삭제되었습니다."));
    }

    // JWT 토큰 추출
    private String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw BusinessRuleException.unauthorized("인증이 필요합니다.");
        }

        return authHeader.substring(7);
    }
}
