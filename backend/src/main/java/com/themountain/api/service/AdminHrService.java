package com.themountain.api.service;

import com.themountain.api.dto.hr.DimJobRequest;
import com.themountain.api.dto.hr.DimJobResponse;
import com.themountain.api.dto.hr.DimLeavePolicyRequest;
import com.themountain.api.dto.hr.DimLeavePolicyResponse;
import com.themountain.api.dto.hr.DimOrganizationRequest;
import com.themountain.api.dto.hr.DimOrganizationResponse;
import com.themountain.api.dto.hr.DimPositionRequest;
import com.themountain.api.dto.hr.DimPositionResponse;
import com.themountain.api.dto.hr.DimRecruitChannelRequest;
import com.themountain.api.dto.hr.DimRecruitChannelResponse;
import com.themountain.api.dto.hr.DimTerminationReasonRequest;
import com.themountain.api.dto.hr.DimTerminationReasonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 기존 HR 마스터 API 서비스 진입점을 유지하면서
 * 리소스별 업무 처리를 전용 Service에 위임하는 façade.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminHrService {

    private final HrJobPositionMasterService hrJobPositionMasterService;
    private final HrOrganizationMasterService hrOrganizationMasterService;
    private final HrRecruitmentMasterService hrRecruitmentMasterService;
    private final HrLeavePolicyMasterService hrLeavePolicyMasterService;

    @Transactional(readOnly = true)
    public Page<DimJobResponse> getJobs(int page, int size) {
        return hrJobPositionMasterService.getJobs(page, size);
    }

    @Transactional
    public DimJobResponse createJob(DimJobRequest req) {
        return hrJobPositionMasterService.createJob(req);
    }

    @Transactional
    public DimJobResponse updateJob(Long jobId, DimJobRequest req) {
        return hrJobPositionMasterService.updateJob(jobId, req);
    }

    @Transactional
    public void deleteJob(Long jobId) {
        hrJobPositionMasterService.deleteJob(jobId);
    }

    @Transactional(readOnly = true)
    public Page<DimOrganizationResponse> getOrganizations(int page, int size) {
        return hrOrganizationMasterService.getOrganizations(page, size);
    }

    @Transactional
    public DimOrganizationResponse createOrganization(DimOrganizationRequest req) {
        return hrOrganizationMasterService.createOrganization(req);
    }

    @Transactional
    public DimOrganizationResponse updateOrganization(
            Long orgId,
            DimOrganizationRequest req
    ) {
        return hrOrganizationMasterService.updateOrganization(orgId, req);
    }

    @Transactional
    public void deleteOrganization(Long orgId) {
        hrOrganizationMasterService.deleteOrganization(orgId);
    }

    @Transactional(readOnly = true)
    public Page<DimPositionResponse> getPositions(int page, int size) {
        return hrJobPositionMasterService.getPositions(page, size);
    }

    @Transactional
    public DimPositionResponse createPosition(DimPositionRequest req) {
        return hrJobPositionMasterService.createPosition(req);
    }

    @Transactional
    public DimPositionResponse updatePosition(
            Long positionId,
            DimPositionRequest req
    ) {
        return hrJobPositionMasterService.updatePosition(positionId, req);
    }

    @Transactional
    public void deletePosition(Long positionId) {
        hrJobPositionMasterService.deletePosition(positionId);
    }

    @Transactional(readOnly = true)
    public Page<DimLeavePolicyResponse> getLeavePolicies(int page, int size) {
        return hrLeavePolicyMasterService.getLeavePolicies(page, size);
    }

    @Transactional
    public DimLeavePolicyResponse createLeavePolicy(DimLeavePolicyRequest req) {
        return hrLeavePolicyMasterService.createLeavePolicy(req);
    }

    @Transactional
    public DimLeavePolicyResponse updateLeavePolicy(Long policyId, DimLeavePolicyRequest req) {
        return hrLeavePolicyMasterService.updateLeavePolicy(policyId, req);
    }

    @Transactional
    public void deleteLeavePolicy(Long policyId) {
        hrLeavePolicyMasterService.deleteLeavePolicy(policyId);
    }

    @Transactional(readOnly = true)
    public Page<DimRecruitChannelResponse> getRecruitChannels(int page, int size) {
        return hrRecruitmentMasterService.getRecruitChannels(page, size);
    }

    @Transactional
    public DimRecruitChannelResponse createRecruitChannel(DimRecruitChannelRequest req) {
        return hrRecruitmentMasterService.createRecruitChannel(req);
    }

    @Transactional
    public DimRecruitChannelResponse updateRecruitChannel(
            String channelId,
            DimRecruitChannelRequest req
    ) {
        return hrRecruitmentMasterService.updateRecruitChannel(channelId, req);
    }

    @Transactional
    public void deleteRecruitChannel(String channelId) {
        hrRecruitmentMasterService.deleteRecruitChannel(channelId);
    }

    @Transactional(readOnly = true)
    public Page<DimTerminationReasonResponse> getTerminationReasons(
            int page,
            int size
    ) {
        return hrRecruitmentMasterService.getTerminationReasons(page, size);
    }

    @Transactional
    public DimTerminationReasonResponse createTerminationReason(
            DimTerminationReasonRequest req
    ) {
        return hrRecruitmentMasterService.createTerminationReason(req);
    }

    @Transactional
    public DimTerminationReasonResponse updateTerminationReason(
            String reasonCode,
            DimTerminationReasonRequest req
    ) {
        return hrRecruitmentMasterService.updateTerminationReason(reasonCode, req);
    }

    @Transactional
    public void deleteTerminationReason(String reasonCode) {
        hrRecruitmentMasterService.deleteTerminationReason(reasonCode);
    }

}
