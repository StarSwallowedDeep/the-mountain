package com.themountain.api.service;

import com.themountain.api.dto.hr.DimLeavePolicyRequest;
import com.themountain.api.dto.hr.DimLeavePolicyResponse;
import com.themountain.api.entity.DimLeavePolicy;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimLeavePolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** 연차 부여 기준 마스터의 조회와 CRUD 처리를 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HrLeavePolicyMasterService {

    private final DimLeavePolicyRepository leavePolicyRepo;

    @Transactional(readOnly = true)
    public Page<DimLeavePolicyResponse> getLeavePolicies(int page, int size) {
        return leavePolicyRepo.findAll(
                PageRequest.of(page, size)
        ).map(DimLeavePolicyResponse::from);
    }

    @Transactional
    public DimLeavePolicyResponse createLeavePolicy(DimLeavePolicyRequest req) {
        validate(req, null);

        LocalDateTime now = LocalDateTime.now();
        DimLeavePolicy policy = new DimLeavePolicy();
        apply(policy, req);
        policy.setCreatedAt(now);
        policy.setUpdatedAt(now);

        return DimLeavePolicyResponse.from(leavePolicyRepo.save(policy));
    }

    @Transactional
    public DimLeavePolicyResponse updateLeavePolicy(Long policyId, DimLeavePolicyRequest req) {
        DimLeavePolicy policy = leavePolicyRepo.findById(policyId)
                .orElseThrow(() -> BusinessRuleException.notFound(
                        "연차 부여 기준을 찾을 수 없습니다: " + policyId
                ));

        validate(req, policyId);

        apply(policy, req);
        policy.setUpdatedAt(LocalDateTime.now());

        return DimLeavePolicyResponse.from(leavePolicyRepo.save(policy));
    }

    @Transactional
    public void deleteLeavePolicy(Long policyId) {
        if (!leavePolicyRepo.existsById(policyId)) {
            throw BusinessRuleException.notFound(
                    "연차 부여 기준을 찾을 수 없습니다: " + policyId
            );
        }

        leavePolicyRepo.deleteById(policyId);
    }

    private void apply(DimLeavePolicy policy, DimLeavePolicyRequest req) {
        policy.setMinYears(req.getMinYears());
        policy.setMaxYears(req.getMaxYears());
        policy.setGrantDays(req.getGrantDays());
        policy.setAccrualType(req.getAccrualType());
    }

    // 발생 방식 검증, 구간 범위 검증, 다른 구간과의 겹침 방지
    private void validate(DimLeavePolicyRequest req, Long selfId) {
        if (!DimLeavePolicy.ACCRUAL_YEARLY.equals(req.getAccrualType())
                && !DimLeavePolicy.ACCRUAL_MONTHLY.equals(req.getAccrualType())) {
            throw BusinessRuleException.badRequest(
                    "발생 방식은 '" + DimLeavePolicy.ACCRUAL_YEARLY + "' 또는 '"
                            + DimLeavePolicy.ACCRUAL_MONTHLY + "'이어야 합니다."
            );
        }

        if (req.getMaxYears() != null && req.getMaxYears() <= req.getMinYears()) {
            throw BusinessRuleException.badRequest(
                    "근속 종료 연수는 시작 연수보다 커야 합니다."
            );
        }

        List<DimLeavePolicy> others = leavePolicyRepo.findAllByOrderByMinYearsAsc();
        for (DimLeavePolicy other : others) {
            if (other.getPolicyId().equals(selfId)) continue;

            int reqEnd = req.getMaxYears() == null ? Integer.MAX_VALUE : req.getMaxYears();
            int otherEnd = other.getMaxYears() == null ? Integer.MAX_VALUE : other.getMaxYears();

            if (req.getMinYears() < otherEnd && other.getMinYears() < reqEnd) {
                throw BusinessRuleException.conflict(
                        "다른 구간과 근속 연수 범위가 겹칩니다: "
                                + other.getMinYears() + "년 이상"
                                + (other.getMaxYears() == null ? "" : " ~ " + other.getMaxYears() + "년 미만")
                );
            }
        }
    }
}