package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.hr.DimEmployeeResponse;
import com.themountain.api.dto.hr.DimJobResponse;
import com.themountain.api.dto.hr.DimOrganizationResponse;
import com.themountain.api.dto.hr.DimPositionResponse;
import com.themountain.api.dto.hr.DimRecruitChannelResponse;
import com.themountain.api.dto.hr.DimTerminationReasonResponse;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.DimJobRepository;
import com.themountain.api.repository.DimOrganizationRepository;
import com.themountain.api.repository.DimPositionRepository;
import com.themountain.api.repository.DimRecruitChannelRepository;
import com.themountain.api.repository.DimTerminationReasonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * HR 운영 데이터 조회·등록·상태 처리를 담당한다.
 * 기존 API 계약과 근태/인사 이력 업무 규칙을 유지한다.
 */

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrMasterDataService {
    private final DimEmployeeRepository employeeRepository;
    private final DimJobRepository jobRepository;
    private final DimOrganizationRepository organizationRepository;
    private final DimPositionRepository positionRepository;
    private final DimRecruitChannelRepository recruitChannelRepository;
    private final DimTerminationReasonRepository terminationReasonRepository;

    public Page<DimEmployeeResponse> listEmployees(Pageable pageable) {
        return ResponseNames.fillPage(employeeRepository.findAll(pageable).map(DimEmployeeResponse::from));
    }

    public Optional<DimEmployeeResponse> getEmployee(String id) {
        return ResponseNames.fillOptional(employeeRepository.findById(id).map(DimEmployeeResponse::from));
    }

    public Page<DimJobResponse> listJobs(Pageable pageable) {
        return jobRepository.findAll(pageable).map(DimJobResponse::from);
    }

    public Optional<DimJobResponse> getJob(Long id) {
        return jobRepository.findById(id).map(DimJobResponse::from);
    }

    public Page<DimOrganizationResponse> listOrganizations(Pageable pageable) {
        return ResponseNames.fillPage(organizationRepository.findAll(pageable).map(DimOrganizationResponse::from));
    }

    public Optional<DimOrganizationResponse> getOrganization(Long id) {
        return ResponseNames.fillOptional(organizationRepository.findById(id).map(DimOrganizationResponse::from));
    }

    public Page<DimPositionResponse> listPositions(Pageable pageable) {
        return positionRepository.findAll(pageable).map(DimPositionResponse::from);
    }

    public Optional<DimPositionResponse> getPosition(Long id) {
        return positionRepository.findById(id).map(DimPositionResponse::from);
    }

    public Page<DimRecruitChannelResponse> listRecruitChannels(Pageable pageable) {
        return recruitChannelRepository.findAll(pageable).map(DimRecruitChannelResponse::from);
    }

    public Optional<DimRecruitChannelResponse> getRecruitChannel(String id) {
        return recruitChannelRepository.findById(id).map(DimRecruitChannelResponse::from);
    }

    public Page<DimTerminationReasonResponse> listTerminationReasons(Pageable pageable) {
        return terminationReasonRepository.findAll(pageable).map(DimTerminationReasonResponse::from);
    }

    public Optional<DimTerminationReasonResponse> getTerminationReason(String id) {
        return terminationReasonRepository.findById(id).map(DimTerminationReasonResponse::from);
    }
}
