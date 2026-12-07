package com.themountain.api.service;

import com.themountain.api.service.support.ResponseNames;

import com.themountain.api.dto.crm.DimCampaignRequest;
import com.themountain.api.dto.crm.DimCampaignResponse;
import com.themountain.api.dto.crm.DimCustomerRequest;
import com.themountain.api.dto.crm.DimCustomerResponse;
import com.themountain.api.dto.crm.FactAdPerformanceRequest;
import com.themountain.api.dto.crm.FactAdPerformanceResponse;
import com.themountain.api.dto.crm.FactCampaignResponseRequest;
import com.themountain.api.dto.crm.FactCampaignResponseResponse;
import com.themountain.api.dto.crm.FactCampaignTargetRequest;
import com.themountain.api.dto.crm.FactCampaignTargetResponse;
import com.themountain.api.dto.crm.FactCouponUsageResponse;
import com.themountain.api.dto.crm.FactCustomerActivityResponse;
import com.themountain.api.dto.crm.FactCustomerCouponListResponse;
import com.themountain.api.dto.crm.FactCustomerCouponResponse;
import com.themountain.api.dto.crm.FactCustomerPointResponse;
import com.themountain.api.dto.crm.FactMarketingCostRequest;
import com.themountain.api.dto.crm.FactMarketingCostResponse;
import com.themountain.api.dto.crm.HistCustomerGradeResponse;
import com.themountain.api.dto.crm.HistDormancyResponse;
import com.themountain.api.entity.DimCampaign;
import com.themountain.api.entity.DimCoupon;
import com.themountain.api.entity.DimCustomer;
import com.themountain.api.entity.FactCampaignResponse;
import com.themountain.api.entity.FactCampaignTarget;
import com.themountain.api.entity.FactCustomerCoupon;
import com.themountain.api.entity.SysLoginAccount;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimCampaignRepository;
import com.themountain.api.repository.DimCouponRepository;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.FactAdPerformanceRepository;
import com.themountain.api.repository.FactCampaignResponseRepository;
import com.themountain.api.repository.FactCampaignTargetRepository;
import com.themountain.api.repository.FactCouponUsageRepository;
import com.themountain.api.repository.FactCustomerActivityRepository;
import com.themountain.api.repository.FactCustomerCouponRepository;
import com.themountain.api.repository.FactCustomerPointRepository;
import com.themountain.api.repository.FactMarketingCostRepository;
import com.themountain.api.repository.HistCustomerGradeRepository;
import com.themountain.api.repository.HistDormancyRepository;
import com.themountain.api.repository.SysLoginAccountRepository;
import com.themountain.api.service.support.MasterCrudSupport;
import com.themountain.api.service.support.ReferenceValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.LocalDate;

/** CRM 및 마케팅 데이터의 조회/등록/수정/삭제와 응답 매핑을 담당한다. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CrmDataService {
    private final DimCustomerRepository customerRepository;
    private final DimCampaignRepository campaignRepository;
    private final FactCampaignTargetRepository campaignTargetRepository;
    private final FactCampaignResponseRepository campaignResponseRepository;
    private final FactAdPerformanceRepository adPerformanceRepository;
    private final FactMarketingCostRepository marketingCostRepository;
    private final FactCustomerCouponRepository customerCouponRepository;
    private final FactCustomerPointRepository customerPointRepository;
    private final FactCustomerActivityRepository customerActivityRepository;
    private final HistCustomerGradeRepository customerGradeRepository;
    private final HistDormancyRepository dormancyRepository;
    private final FactCouponUsageRepository couponUsageRepository;
    private final DimCouponRepository couponRepository;
    private final SysLoginAccountRepository loginAccountRepository;
    private final ReferenceValidator validator;

    // ===== 고객 마스터 =====
    public Page<DimCustomerResponse> listCustomers(Pageable pageable) {
        // 비회원(GUEST)은 목록에서 빼고, 검색어·최신순은 공통 리포지토리가 처리한다.
        Specification<DimCustomer> notGuest = (root, query, cb) -> cb.notEqual(root.get("customerId"), "GUEST");
        Page<DimCustomerResponse> page = customerRepository.findAll(notGuest, pageable).map(DimCustomerResponse::from);
        fillEmails(page.getContent());
        return page;
    }
    public Optional<DimCustomerResponse> getCustomer(String id) {
        Optional<DimCustomerResponse> result = customerRepository.findById(id).map(DimCustomerResponse::from);
        result.ifPresent(r -> fillEmails(List.of(r)));
        return result;
    }
    // 고객 등록은 쇼핑몰 회원가입(AuthService)에서만 한다. 어드민 등록은 제거했다.
    @Transactional
    public Optional<DimCustomerResponse> updateCustomer(String id, DimCustomerRequest request) {
        validateCustomer(id, request);
        Optional<DimCustomerResponse> result = MasterCrudSupport.update(customerRepository, id, request, DimCustomer::new, DimCustomer::setCustomerId, DimCustomerResponse::from);
        result.ifPresent(r -> fillEmails(List.of(r)));
        return result;
    }
    private static final Set<String> CUSTOMER_GRADES = Set.of("VIP", "GOLD", "SILVER", "BRONZE");

    private void validateCustomer(String id, DimCustomerRequest request) {
        if ("GUEST".equals(id)) {
            throw BusinessRuleException.badRequest("비회원(GUEST)은 수정할 수 없습니다.");
        }
        if (request.getGrade() != null && !request.getGrade().isBlank() && !CUSTOMER_GRADES.contains(request.getGrade())) {
            throw BusinessRuleException.badRequest("등급은 VIP/GOLD/SILVER/BRONZE 중 하나여야 합니다.");
        }
        if (request.getJoinDate().isAfter(LocalDate.now())) {
            throw BusinessRuleException.badRequest("가입일은 오늘 이후로 정할 수 없습니다.");
        }
        boolean hasWithdrawalCode = request.getWithdrawalCd() != null && !request.getWithdrawalCd().isBlank();
        if (hasWithdrawalCode != (request.getWithdrawalDt() != null)) {
            throw BusinessRuleException.badRequest("탈퇴 코드와 탈퇴 일시는 함께 입력하거나 함께 비워야 합니다.");
        }
    }

    /** 로그인 이메일은 어드민 고객 화면 전용이다. 고객 ID를 모아 한 번에 조회한다. */
    private void fillEmails(List<DimCustomerResponse> rows) {
        List<String> ids = rows.stream().map(DimCustomerResponse::getCustomerId).toList();
        if (ids.isEmpty()) return;
        Map<String, String> emails = loginAccountRepository.findByAccountTypeAndRefIdIn("고객", ids).stream()
                .collect(Collectors.toMap(SysLoginAccount::getRefId, SysLoginAccount::getEmail, (a, b) -> a));
        rows.forEach(r -> r.setEmail(emails.get(r.getCustomerId())));
    }

    // ===== 캠페인 마스터 =====
    public Page<DimCampaignResponse> listCampaigns(Pageable p) { return campaignRepository.findAll(p).map(DimCampaignResponse::from); }
    public Optional<DimCampaignResponse> getCampaign(Long id) { return campaignRepository.findById(id).map(DimCampaignResponse::from); }
    @Transactional public DimCampaignResponse createCampaign(DimCampaignRequest r) { DimCampaign e = r.toEntity(); e.setCampaignId(null); return DimCampaignResponse.from(campaignRepository.save(e)); }
    @Transactional public Optional<DimCampaignResponse> updateCampaign(Long id, DimCampaignRequest r) {
        return MasterCrudSupport.update(campaignRepository, id, r, DimCampaign::new, DimCampaign::setCampaignId, DimCampaignResponse::from);
    }
    @Transactional
    public boolean deleteCampaign(Long id) {
        return deleteIfExists(campaignRepository, id);
    }

    // ===== 단순 캠페인/마케팅 데이터 =====
    public Page<FactCampaignTargetResponse> listCampaignTargets(Pageable p) { return ResponseNames.fillPage(campaignTargetRepository.findAll(p).map(FactCampaignTargetResponse::from)); }
    public Optional<FactCampaignTargetResponse> getCampaignTarget(Long id) { return ResponseNames.fillOptional(campaignTargetRepository.findById(id).map(FactCampaignTargetResponse::from)); }
    @Transactional
    public List<FactCampaignTargetResponse> createCampaignTargets(FactCampaignTargetRequest r) {
        validator.check(campaignRepository, r.getCampaignId(), "캠페인");
        List<String> customerIds = requireCustomers(r.getCustomerIds());
        List<String> duplicated = campaignTargetRepository.findByCampaignIdAndCustomerIdIn(r.getCampaignId(), customerIds).stream()
                .map(FactCampaignTarget::getCustomerId).toList();
        if (!duplicated.isEmpty()) {
            throw BusinessRuleException.conflict("이미 이 캠페인의 타깃으로 등록된 고객이 있습니다: " + joinIds(duplicated));
        }
        List<FactCampaignTarget> saved = campaignTargetRepository.saveAll(customerIds.stream().map(r::toEntity).toList());
        return ResponseNames.fillList(saved.stream().map(FactCampaignTargetResponse::from).toList());
    }
    /** 응답 등록 화면의 고객 선택지: 선택한 캠페인의 타깃 고객만 한 페이지씩 준다(ID 부분 검색). */
    public Page<FactCampaignTargetResponse> listCampaignTargetsOf(Long campaignId, String q, Pageable p) {
        String keyword = q == null ? "" : q.trim();
        return ResponseNames.fillPage(campaignTargetRepository.findByCampaignIdAndCustomerIdContaining(campaignId, keyword,
                PageRequest.of(p.getPageNumber(), p.getPageSize(), Sort.by(Sort.Direction.DESC, "createdAt", "targetId"))).map(FactCampaignTargetResponse::from));
    }
    @Transactional
    public boolean deleteCampaignTarget(Long id) {
        return deleteIfExists(campaignTargetRepository, id);
    }

    public Page<FactCampaignResponseResponse> listCampaignResponses(Pageable p) { return ResponseNames.fillPage(campaignResponseRepository.findAll(p).map(FactCampaignResponseResponse::from)); }
    public Optional<FactCampaignResponseResponse> getCampaignResponse(Long id) { return ResponseNames.fillOptional(campaignResponseRepository.findById(id).map(FactCampaignResponseResponse::from)); }
    @Transactional
    public List<FactCampaignResponseResponse> createCampaignResponses(FactCampaignResponseRequest r) {
        validator.check(campaignRepository, r.getCampaignId(), "캠페인");
        List<String> customerIds = requireCustomers(r.getCustomerIds());
        Set<String> targets = campaignTargetRepository.findByCampaignIdAndCustomerIdIn(r.getCampaignId(), customerIds).stream()
                .map(FactCampaignTarget::getCustomerId).collect(Collectors.toSet());
        List<String> notTargets = customerIds.stream().filter(id -> !targets.contains(id)).toList();
        if (!notTargets.isEmpty()) {
            throw BusinessRuleException.badRequest("이 캠페인의 타깃으로 등록된 고객만 응답을 등록할 수 있습니다: " + joinIds(notTargets));
        }
        List<String> duplicated = campaignResponseRepository.findByCampaignIdAndResponseTypeAndResponseDateAndCustomerIdIn(
                r.getCampaignId(), r.getResponseType(), r.getResponseDate(), customerIds).stream()
                .map(FactCampaignResponse::getCustomerId).toList();
        if (!duplicated.isEmpty()) {
            throw BusinessRuleException.conflict("같은 응답이 이미 등록된 고객이 있습니다: " + joinIds(duplicated));
        }
        List<FactCampaignResponse> saved = campaignResponseRepository.saveAll(customerIds.stream().map(r::toEntity).toList());
        return ResponseNames.fillList(saved.stream().map(FactCampaignResponseResponse::from).toList());
    }
    @Transactional
    public boolean deleteCampaignResponse(Long id) {
        return deleteIfExists(campaignResponseRepository, id);
    }

    public Page<FactAdPerformanceResponse> listAdPerformance(Pageable p) { return ResponseNames.fillPage(adPerformanceRepository.findAll(p).map(FactAdPerformanceResponse::from)); }
    public Optional<FactAdPerformanceResponse> getAdPerformance(Long id) { return ResponseNames.fillOptional(adPerformanceRepository.findById(id).map(FactAdPerformanceResponse::from)); }
    @Transactional
    public FactAdPerformanceResponse createAdPerformance(FactAdPerformanceRequest r) {
        validator.check(campaignRepository, r.getCampaignId(), "캠페인");
        if (adPerformanceRepository.existsByCampaignIdAndAdDate(r.getCampaignId(), r.getAdDate())) {
            throw BusinessRuleException.conflict("같은 캠페인의 같은 날짜 광고 성과가 이미 등록되어 있습니다.");
        }
        return ResponseNames.fillOne(FactAdPerformanceResponse.from(adPerformanceRepository.save(r.toEntity())));
    }
    @Transactional
    public boolean deleteAdPerformance(Long id) {
        return deleteIfExists(adPerformanceRepository, id);
    }

    public Page<FactMarketingCostResponse> listMarketingCosts(Pageable p) { return ResponseNames.fillPage(marketingCostRepository.findAll(p).map(FactMarketingCostResponse::from)); }
    public Optional<FactMarketingCostResponse> getMarketingCost(Long id) { return ResponseNames.fillOptional(marketingCostRepository.findById(id).map(FactMarketingCostResponse::from)); }
    @Transactional public FactMarketingCostResponse createMarketingCost(FactMarketingCostRequest r) { validator.check(campaignRepository, r.getCampaignId(), "캠페인"); return ResponseNames.fillOne(FactMarketingCostResponse.from(marketingCostRepository.save(r.toEntity()))); }
    @Transactional
    public boolean deleteMarketingCost(Long id) {
        return deleteIfExists(marketingCostRepository, id);
    }

    // ===== 고객 쿠폰: 기존 목록 응답의 고객명/쿠폰명 보강 유지 =====
    public Page<FactCustomerCouponListResponse> listCustomerCoupons(Pageable pageable) {
        Page<FactCustomerCoupon> page = customerCouponRepository.findAll(pageable);
        List<String> customerIds = page.getContent().stream().map(FactCustomerCoupon::getCustomerId).distinct().toList();
        List<Long> couponIds = page.getContent().stream().map(FactCustomerCoupon::getCouponId).distinct().toList();
        Map<String, String> customerNames = customerRepository.findAllById(customerIds).stream()
                .collect(Collectors.toMap(DimCustomer::getCustomerId, c -> c.getName() == null ? "" : c.getName()));
        Map<Long, String> couponNames = couponRepository.findAllById(couponIds).stream()
                .collect(Collectors.toMap(DimCoupon::getCouponId, c -> c.getCouponName() == null ? "" : c.getCouponName()));
        return page.map(row -> new FactCustomerCouponListResponse(row.getCustomerCouponId(), row.getCustomerId(),
                customerNames.getOrDefault(row.getCustomerId(), "정보 없음"), row.getCouponId(),
                couponNames.getOrDefault(row.getCouponId(), "정보 없음"), row.getIssuedDate(), row.getUsed(),
                row.getCreatedAt(), row.getUpdatedAt()));
    }
    public Optional<FactCustomerCouponResponse> getCustomerCoupon(Long id) { return ResponseNames.fillOptional(customerCouponRepository.findById(id).map(FactCustomerCouponResponse::from)); }
    // 고객 쿠폰은 쿠폰 마스터의 '발급'(AdminEventsService.issueCoupon)으로만 생성한다. 어드민 직접 등록은 제거했다.
    @Transactional
    public boolean deleteCustomerCoupon(Long id) {
        FactCustomerCoupon row = customerCouponRepository.findById(id).orElse(null);
        if (row == null) return false;
        if ("Y".equals(row.getUsed())) {
            throw BusinessRuleException.badRequest("이미 사용한 고객 쿠폰은 삭제할 수 없습니다.");
        }
        couponRepository.findById(row.getCouponId()).ifPresent(coupon ->
                coupon.setIssueCount(Math.max(0, coupon.getIssueCount() - 1))); // 발급 수를 실제 발급 행과 맞춘다
        return deleteIfExists(customerCouponRepository, id);
    }

    // ===== 조회 전용 고객 이력 =====
    public Page<FactCustomerPointResponse> listCustomerPoints(Pageable p) { return customerPointRepository.findAll(p).map(FactCustomerPointResponse::from); }
    public Optional<FactCustomerPointResponse> getCustomerPoint(Long id) { return customerPointRepository.findById(id).map(FactCustomerPointResponse::from); }
    public Page<FactCustomerActivityResponse> listCustomerActivities(Pageable p) { return customerActivityRepository.findAll(p).map(FactCustomerActivityResponse::from); }
    public Optional<FactCustomerActivityResponse> getCustomerActivity(Long id) { return customerActivityRepository.findById(id).map(FactCustomerActivityResponse::from); }
    public Page<HistCustomerGradeResponse> listCustomerGrades(Pageable p) { return customerGradeRepository.findAll(p).map(HistCustomerGradeResponse::from); }
    public Optional<HistCustomerGradeResponse> getCustomerGrade(Long id) { return customerGradeRepository.findById(id).map(HistCustomerGradeResponse::from); }
    public Page<HistDormancyResponse> listDormancyHistory(Pageable p) { return dormancyRepository.findAll(p).map(HistDormancyResponse::from); }
    public Optional<HistDormancyResponse> getDormancyHistory(Long id) { return dormancyRepository.findById(id).map(HistDormancyResponse::from); }
    public Page<FactCouponUsageResponse> listCouponUsage(Pageable p) { return ResponseNames.fillPage(couponUsageRepository.findAll(p).map(FactCouponUsageResponse::from)); }
    public Optional<FactCouponUsageResponse> getCouponUsage(Long id) { return ResponseNames.fillOptional(couponUsageRepository.findById(id).map(FactCouponUsageResponse::from)); }

    private <E, ID> boolean deleteIfExists(JpaRepository<E, ID> repository, ID id) {
        return MasterCrudSupport.delete(repository, id);
    }

    /** 중복을 제거하고(입력 순서 유지), 등록되지 않았거나 비회원인 고객이 있으면 400을 던진다. 조회는 한 번에 한다. */
    private List<String> requireCustomers(List<String> requested) {
        List<String> ids = requested.stream().filter(id -> id != null && !id.isBlank()).distinct().toList();
        if (ids.isEmpty()) throw BusinessRuleException.badRequest("고객을 한 명 이상 선택해 주세요.");
        Set<String> found = customerRepository.findAllById(ids).stream().map(DimCustomer::getCustomerId).collect(Collectors.toSet());
        List<String> missing = ids.stream().filter(id -> !found.contains(id) || "GUEST".equals(id)).toList();
        if (!missing.isEmpty()) throw BusinessRuleException.badRequest("선택한 고객을 찾을 수 없습니다: " + joinIds(missing));
        return ids;
    }

    private static String joinIds(List<String> ids) {
        String head = String.join(", ", ids.stream().limit(5).toList());
        return ids.size() > 5 ? head + " 외 " + (ids.size() - 5) + "명" : head;
    }

}
