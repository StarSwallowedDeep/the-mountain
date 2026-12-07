package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.exception.BusinessRuleException;

import com.themountain.api.dto.hr.DimOrganizationResponse;
import com.themountain.api.dto.hr.DimOrganizationRequest;
import com.themountain.api.entity.DimOrganization;
import com.themountain.api.repository.DimOrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** 조직 마스터 CRUD와 기존 조직 계층 검증을 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrOrganizationMasterService {

    private final DimOrganizationRepository orgRepo;

    @Transactional(readOnly = true)
    public Page<DimOrganizationResponse> getOrganizations(int page, int size) {
        return ResponseNames.fillPage(orgRepo.findAll(
                PageRequest.of(page, size)
        ).map(DimOrganizationResponse::from));
    }

    @Transactional
    public DimOrganizationResponse createOrganization(DimOrganizationRequest req) {
        validateOrganizationRequest(req, null);

        LocalDateTime now = LocalDateTime.now();

        DimOrganization org = new DimOrganization();

        // orgId는 DB IDENTITY 전략으로 자동 생성
        org.setOrgName(req.getOrgName());
        org.setParentOrgId(req.getParentOrgId());
        org.setOrgLevel(req.getOrgLevel());
        org.setOrgType(req.getOrgType());
        org.setCreatedAt(now);
        org.setUpdatedAt(now);

        return ResponseNames.fillOne(DimOrganizationResponse.from(orgRepo.save(org)));
    }

    @Transactional
    public DimOrganizationResponse updateOrganization(
            Long orgId,
            DimOrganizationRequest req
    ) {
        DimOrganization org = orgRepo.findById(orgId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "조직을 찾을 수 없습니다: " + orgId
                ));

        validateOrganizationRequest(req, orgId);

        org.setOrgName(req.getOrgName());
        org.setParentOrgId(req.getParentOrgId());
        org.setOrgLevel(req.getOrgLevel());
        org.setOrgType(req.getOrgType());
        org.setUpdatedAt(LocalDateTime.now());

        return ResponseNames.fillOne(DimOrganizationResponse.from(orgRepo.save(org)));
    }

    @Transactional
    public void deleteOrganization(Long orgId) {
        if (!orgRepo.existsById(orgId)) {
            throw BusinessRuleException.notFound(
                    "조직을 찾을 수 없습니다: " + orgId
            );
        }

        boolean hasChildOrganizations = orgRepo.existsByParentOrgId(orgId);

        if (hasChildOrganizations) {
            throw BusinessRuleException.badRequest(
                    "하위 조직이 존재합니다. 하위 팀을 먼저 이동하거나 삭제해 주세요."
            );
        }

        orgRepo.deleteById(orgId);
    }

    private void validateOrganizationRequest(
            DimOrganizationRequest req,
            Long currentOrgId
    ) {
        String orgLevel = req.getOrgLevel();
        Long parentOrgId = req.getParentOrgId();

        if (!"본부".equals(orgLevel) && !"팀".equals(orgLevel)) {
            throw BusinessRuleException.badRequest(
                    "조직 레벨은 본부 또는 팀이어야 합니다."
            );
        }

        if ("본부".equals(orgLevel)) {
            if (parentOrgId != null) {
                throw BusinessRuleException.badRequest(
                        "본부에는 상위 조직을 지정할 수 없습니다."
                );
            }

            return;
        }

        if (parentOrgId == null) {
            throw BusinessRuleException.badRequest(
                    "팀은 상위 본부를 반드시 선택해야 합니다."
            );
        }

        if (currentOrgId != null && currentOrgId.equals(parentOrgId)) {
            throw BusinessRuleException.badRequest(
                    "자기 자신을 상위 조직으로 지정할 수 없습니다."
            );
        }

        DimOrganization parent = orgRepo.findById(parentOrgId)
                .orElseThrow(() -> BusinessRuleException.badRequest(
                        "선택한 상위 조직을 찾을 수 없습니다: " + parentOrgId
                ));

        if (!"본부".equals(parent.getOrgLevel())) {
            throw BusinessRuleException.badRequest(
                    "팀의 상위 조직은 본부만 선택할 수 있습니다."
            );
        }

        // 기존 본부에 하위 팀이 있는 경우 해당 조직을 팀으로 바꿀 수 없습니다.
        if (currentOrgId != null) {
            boolean hasChildOrganizations = orgRepo.existsByParentOrgId(currentOrgId);

            if (hasChildOrganizations) {
                throw BusinessRuleException.badRequest(
                        "하위 조직이 있는 본부는 팀으로 변경할 수 없습니다."
                );
            }
        }
    }

}
