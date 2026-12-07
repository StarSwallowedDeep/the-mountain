package com.themountain.api.controller;


import com.themountain.api.dto.hr.DimJobRequest;
import com.themountain.api.dto.hr.DimLeavePolicyRequest;
import com.themountain.api.dto.hr.DimOrganizationRequest;
import com.themountain.api.dto.hr.DimPositionRequest;
import com.themountain.api.dto.hr.DimRecruitChannelRequest;
import com.themountain.api.dto.hr.DimTerminationReasonRequest;
import com.themountain.api.service.AdminHrService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/hr")
@RequiredArgsConstructor
public class AdminHrController {

    private final AdminHrService hrService;

    // ===== 직무 =====
    @GetMapping("/jobs")
    public ResponseEntity<Page<?>> getJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(hrService.getJobs(page, size));
    }

    @PostMapping("/jobs")
    public ResponseEntity<?> createJob(@Valid @RequestBody DimJobRequest req) {
        return ResponseEntity.ok(hrService.createJob(req));
    }

    @PutMapping("/jobs/{jobId}")
    public ResponseEntity<?> updateJob(
            @PathVariable Long jobId,
            @Valid @RequestBody DimJobRequest req
    ) {
        return ResponseEntity.ok(hrService.updateJob(jobId, req));
    }

    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<?> deleteJob(@PathVariable Long jobId) {
        hrService.deleteJob(jobId);
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }

    // ===== 연차 부여 기준 =====
    @GetMapping("/leave-policies")
    public ResponseEntity<Page<?>> getLeavePolicies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(hrService.getLeavePolicies(page, size));
    }

    @PostMapping("/leave-policies")
    public ResponseEntity<?> createLeavePolicy(@Valid @RequestBody DimLeavePolicyRequest req) {
        return ResponseEntity.ok(hrService.createLeavePolicy(req));
    }

    @PutMapping("/leave-policies/{policyId}")
    public ResponseEntity<?> updateLeavePolicy(
            @PathVariable Long policyId,
            @Valid @RequestBody DimLeavePolicyRequest req
    ) {
        return ResponseEntity.ok(hrService.updateLeavePolicy(policyId, req));
    }

    @DeleteMapping("/leave-policies/{policyId}")
    public ResponseEntity<?> deleteLeavePolicy(@PathVariable Long policyId) {
        hrService.deleteLeavePolicy(policyId);
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }

    // ===== 조직 =====
    @GetMapping("/organizations")
    public ResponseEntity<Page<?>> getOrganizations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(hrService.getOrganizations(page, size));
    }

    @PostMapping("/organizations")
    public ResponseEntity<?> createOrganization(
            @Valid @RequestBody DimOrganizationRequest req
    ) {
        return ResponseEntity.ok(hrService.createOrganization(req));
    }

    @PutMapping("/organizations/{orgId}")
    public ResponseEntity<?> updateOrganization(
            @PathVariable Long orgId,
            @Valid @RequestBody DimOrganizationRequest req
    ) {
        return ResponseEntity.ok(
                hrService.updateOrganization(orgId, req)
        );
    }

    @DeleteMapping("/organizations/{orgId}")
    public ResponseEntity<?> deleteOrganization(@PathVariable Long orgId) {
        hrService.deleteOrganization(orgId);
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }

    // ===== 직급 =====
    @GetMapping("/positions")
    public ResponseEntity<Page<?>> getPositions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(hrService.getPositions(page, size));
    }

    @PostMapping("/positions")
    public ResponseEntity<?> createPosition(@Valid @RequestBody DimPositionRequest req) {
        return ResponseEntity.ok(hrService.createPosition(req));
    }

    @PutMapping("/positions/{positionId}")
    public ResponseEntity<?> updatePosition(
            @PathVariable Long positionId,
            @Valid @RequestBody DimPositionRequest req
    ) {
        return ResponseEntity.ok(
                hrService.updatePosition(positionId, req)
        );
    }

    @DeleteMapping("/positions/{positionId}")
    public ResponseEntity<?> deletePosition(@PathVariable Long positionId) {
        hrService.deletePosition(positionId);
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }

    // ===== 채용 채널 =====
    @GetMapping("/recruit-channels")
    public ResponseEntity<Page<?>> getRecruitChannels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(hrService.getRecruitChannels(page, size));
    }

    @PostMapping("/recruit-channels")
    public ResponseEntity<?> createRecruitChannel(
            @Valid @RequestBody DimRecruitChannelRequest req
    ) {
        return ResponseEntity.ok(hrService.createRecruitChannel(req));
    }

    @PutMapping("/recruit-channels/{channelId}")
    public ResponseEntity<?> updateRecruitChannel(
            @PathVariable String channelId,
            @Valid @RequestBody DimRecruitChannelRequest req
    ) {
        return ResponseEntity.ok(
                hrService.updateRecruitChannel(channelId, req)
        );
    }

    @DeleteMapping("/recruit-channels/{channelId}")
    public ResponseEntity<?> deleteRecruitChannel(@PathVariable String channelId) {
        hrService.deleteRecruitChannel(channelId);
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }

    // ===== 퇴직 사유 =====
    @GetMapping("/termination-reasons")
    public ResponseEntity<Page<?>> getTerminationReasons(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(hrService.getTerminationReasons(page, size));
    }

    @PostMapping("/termination-reasons")
    public ResponseEntity<?> createTerminationReason(
            @Valid @RequestBody DimTerminationReasonRequest req
    ) {
        return ResponseEntity.ok(hrService.createTerminationReason(req));
    }

    @PutMapping("/termination-reasons/{reasonCode}")
    public ResponseEntity<?> updateTerminationReason(
            @PathVariable String reasonCode,
            @Valid @RequestBody DimTerminationReasonRequest req
    ) {
        return ResponseEntity.ok(
                hrService.updateTerminationReason(reasonCode, req)
        );
    }

    @DeleteMapping("/termination-reasons/{reasonCode}")
    public ResponseEntity<?> deleteTerminationReason(@PathVariable String reasonCode) {
        hrService.deleteTerminationReason(reasonCode);
        return ResponseEntity.ok(Map.of("message", "삭제되었습니다."));
    }
}
