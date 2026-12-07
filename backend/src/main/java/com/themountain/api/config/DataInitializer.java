package com.themountain.api.config;

import com.themountain.api.entity.DimBrand;
import com.themountain.api.entity.DimCategory;
import com.themountain.api.entity.DimChannel;
import com.themountain.api.entity.DimCollection;
import com.themountain.api.entity.DimCustomer;
import com.themountain.api.entity.DimEmployee;
import com.themountain.api.entity.DimEvent;
import com.themountain.api.entity.DimJob;
import com.themountain.api.entity.DimLeavePolicy;
import com.themountain.api.entity.DimOrganization;
import com.themountain.api.entity.DimPosition;
import com.themountain.api.entity.DimPricePolicy;
import com.themountain.api.entity.DimProduct;
import com.themountain.api.entity.DimProductColor;
import com.themountain.api.entity.DimProductMaster;
import com.themountain.api.entity.DimProductOption;
import com.themountain.api.entity.DimProductSize;
import com.themountain.api.entity.DimProductStyle;
import com.themountain.api.entity.DimRecruitChannel;
import com.themountain.api.entity.DimSeason;
import com.themountain.api.entity.DimTerminationReason;
import com.themountain.api.entity.DimWarehouse;
import com.themountain.api.entity.HistProductPrice;
import com.themountain.api.entity.SysLoginAccount;
import com.themountain.api.repository.DimBrandRepository;
import com.themountain.api.repository.DimCategoryRepository;
import com.themountain.api.repository.DimChannelRepository;
import com.themountain.api.repository.DimCollectionRepository;
import com.themountain.api.repository.DimCustomerRepository;
import com.themountain.api.repository.DimEmployeeRepository;
import com.themountain.api.repository.DimEventRepository;
import com.themountain.api.repository.DimJobRepository;
import com.themountain.api.repository.DimLeavePolicyRepository;
import com.themountain.api.repository.DimOrganizationRepository;
import com.themountain.api.repository.DimPositionRepository;
import com.themountain.api.repository.DimPricePolicyRepository;
import com.themountain.api.repository.DimProductColorRepository;
import com.themountain.api.repository.DimProductMasterRepository;
import com.themountain.api.repository.DimProductOptionRepository;
import com.themountain.api.repository.DimProductRepository;
import com.themountain.api.repository.DimProductSizeRepository;
import com.themountain.api.repository.DimProductStyleRepository;
import com.themountain.api.repository.DimRecruitChannelRepository;
import com.themountain.api.repository.DimSeasonRepository;
import com.themountain.api.repository.DimTerminationReasonRepository;
import com.themountain.api.repository.DimWarehouseRepository;
import com.themountain.api.repository.HistProductPriceRepository;
import com.themountain.api.repository.SysLoginAccountRepository;
import com.themountain.api.service.InventoryService;
import com.themountain.api.service.DimProductMasterService;
import com.themountain.api.service.MasterCodeSequenceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final DimOrganizationRepository orgRepo;
    private final DimPositionRepository positionRepo;
    private final DimJobRepository jobRepo;

    private final DimRecruitChannelRepository recruitChannelRepo;
    private final DimTerminationReasonRepository terminationReasonRepo;
    private final DimLeavePolicyRepository leavePolicyRepo;

    private final DimEmployeeRepository employeeRepo;
    private final SysLoginAccountRepository loginAccountRepo;
    private final PasswordEncoder passwordEncoder;

    private final MasterCodeSequenceService codeSequenceService;
    private final JdbcTemplate jdbcTemplate;

    private final DimCustomerRepository customerRepo;
    private final DimChannelRepository channelRepo;
    private final DimWarehouseRepository warehouseRepo;
    private final DimProductRepository productRepo;

    private final InventoryService inventoryService;
    private final DimProductMasterService masterService;

    private final DimCategoryRepository categoryRepo;
    private final DimBrandRepository brandRepo;
    private final DimSeasonRepository seasonRepo;
    private final DimProductColorRepository colorRepo;
    private final DimProductSizeRepository sizeRepo;
    private final DimProductMasterRepository masterRepo;
    private final DimProductOptionRepository optionRepo;
    private final DimCollectionRepository collectionRepo;
    private final DimProductStyleRepository styleRepo;

    // 가격 정책 및 가격 이력 Repository
    private final DimPricePolicyRepository pricePolicyRepo;
    private final HistProductPriceRepository priceHistoryRepo;

    private final DimEventRepository eventRepo;

    @Override
    public void run(String... args) {

        // String 업무 코드 시퀀스 초기화
        initializeMasterCodeSequence();
        backfillLegacySupplierInvoiceNumbers();

        // 채용 채널 및 퇴직 사유 초기 데이터 생성
        createDefaultRecruitChannels();
        createDefaultTerminationReasons();
        createDefaultLeavePolicies();

        createDefaultOrganizations();
        createDefaultPositions();
        createDefaultJobs();
        createDefaultAdmin();

        createGuestCustomer();
        createDefaultChannel();
        createDefaultWarehouse();

        backfillProductStatus();

        createDefaultCategories();
        createDefaultBrands();
        createDefaultSeasons();
        createDefaultColors();
        createDefaultSizes();

        createSampleProducts();

        // 상품 상세정보 기본값 자동 생성
        int initializedDetails = masterService.initializeMissingDetails();

        if (initializedDetails > 0) {
            log.info(
                    "상품 상세정보 기본값 초기화 완료: {}건",
                    initializedDetails
            );
        }

        // 정상가 정책 및 상품별 가격 자동 등록
        createDefaultPricePolicy();
        createSampleProductPrices();

        // 이벤트 페이지용 샘플 이벤트 (이미지는 더미 URL)
        createSampleEvents();
    }

    // =====================================================
    // String 업무 코드 시퀀스 초기화
    // =====================================================

    private void initializeMasterCodeSequence() {
        // 기존 값의 최대 순번을 반영해 신규 코드가 기존 코드와 겹치지 않도록 한다.
        // 같은 CH 접두사를 사용하는 판매 채널과 채용 채널은 서로 다른 시퀀스로 관리한다.
        codeSequenceService.synchronizeExistingSequences();
    }

    /**
     * 기존 시스템은 invoice_id에 공급업체 원본 인보이스 번호를 저장했다.
     * 신규 구조에서는 invoice_id를 내부 PINV 번호로 사용하므로, 기존 값은 별도
     * supplier_invoice_no 컬럼에 먼저 복사하되 기존 PK/FK 값은 절대 변경하지 않는다.
     * Hibernate ddl-auto=update가 컬럼을 추가한 다음 CommandLineRunner에서 실행된다.
     */
    private void backfillLegacySupplierInvoiceNumbers() {
        int updated = jdbcTemplate.update("""
                UPDATE fact_purchase_invoice
                   SET supplier_invoice_no = invoice_id
                 WHERE (supplier_invoice_no IS NULL OR TRIM(supplier_invoice_no) = '')
                   AND invoice_id IS NOT NULL
                """);
        if (updated > 0) {
            log.info("기존 공급업체 인보이스 번호 보존 완료: {}건", updated);
        }
    }

    // =====================================================
    // 기본 채용 채널 데이터 생성
    // =====================================================

    private void createDefaultRecruitChannels() {

        List<String> channelNames = List.of(
                "회사 홈페이지",
                "사람인",
                "잡코리아",
                "원티드",
                "지인 추천",
                "기타"
        );

        // 이미 존재하는 채널명은 건너뛰어 중복 생성을 방지합니다.
        Set<String> existingNames =
                recruitChannelRepo.findAll().stream()
                        .map(DimRecruitChannel::getChannelName)
                        .collect(Collectors.toSet());

        int inserted = 0;
        LocalDateTime now = LocalDateTime.now();

        for (String channelName : channelNames) {

            if (existingNames.contains(channelName)) {
                continue;
            }

            DimRecruitChannel channel = new DimRecruitChannel();

            // 채용 채널 ID 자동 발급
            channel.setChannelId(
                    codeSequenceService.nextCode("CH")
            );

            channel.setChannelName(channelName);
            channel.setCreatedAt(now);
            channel.setUpdatedAt(now);

            recruitChannelRepo.save(channel);

            existingNames.add(channelName);
            inserted++;
        }

        if (inserted > 0) {
            log.info(
                    "기본 채용 채널 데이터 생성 완료 ({}건)",
                    inserted
            );
        }
    }

    // =====================================================
    // 기본 퇴직 사유 데이터 생성
    // =====================================================

    // 근로기준법 기준 연차 부여 기준 (회사 규정에 맞게 마스터에서 수정 가능)
    private void createDefaultLeavePolicies() {
        if (leavePolicyRepo.count() > 0) return;

        LocalDateTime now = LocalDateTime.now();

        // {시작 연수(이상), 종료 연수(미만, null=상한 없음), 부여일수, 발생 방식}
        Object[][] policies = {
                {0, 1, 11, DimLeavePolicy.ACCRUAL_MONTHLY},
                {1, 3, 15, DimLeavePolicy.ACCRUAL_YEARLY},
                {3, 5, 16, DimLeavePolicy.ACCRUAL_YEARLY},
                {5, 7, 17, DimLeavePolicy.ACCRUAL_YEARLY},
                {7, 9, 18, DimLeavePolicy.ACCRUAL_YEARLY},
                {9, 11, 19, DimLeavePolicy.ACCRUAL_YEARLY},
                {11, 13, 20, DimLeavePolicy.ACCRUAL_YEARLY},
                {13, 15, 21, DimLeavePolicy.ACCRUAL_YEARLY},
                {15, 17, 22, DimLeavePolicy.ACCRUAL_YEARLY},
                {17, 19, 23, DimLeavePolicy.ACCRUAL_YEARLY},
                {19, 21, 24, DimLeavePolicy.ACCRUAL_YEARLY},
                {21, null, 25, DimLeavePolicy.ACCRUAL_YEARLY}
        };

        for (Object[] row : policies) {
            DimLeavePolicy policy = new DimLeavePolicy();
            policy.setMinYears((Integer) row[0]);
            policy.setMaxYears((Integer) row[1]);
            policy.setGrantDays(BigDecimal.valueOf((Integer) row[2]));
            policy.setAccrualType((String) row[3]);
            policy.setCreatedAt(now);
            policy.setUpdatedAt(now);
            leavePolicyRepo.save(policy);
        }

        log.info("기본 연차 부여 기준 생성 완료 ({}건)", policies.length);
    }
    private void createDefaultTerminationReasons() {

        // {reasonName, category}
        List<Object[]> reasons = List.of(
                new Object[]{"개인 사정", "자발"},
                new Object[]{"이직", "자발"},
                new Object[]{"경력 개발", "자발"},
                new Object[]{"정년퇴직", "자발"},
                new Object[]{"계약 만료", "비자발"},
                new Object[]{"조직 개편", "비자발"},
                new Object[]{"경영상 사유", "비자발"}
        );

        // 이미 존재하는 사유명·분류 조합은 건너뛰어 중복 생성을 방지합니다.
        Set<String> existingReasons =
                terminationReasonRepo.findAll().stream()
                        .map(reason ->
                                reason.getReasonName()
                                        + "|"
                                        + reason.getCategory()
                        )
                        .collect(Collectors.toSet());

        int inserted = 0;
        LocalDateTime now = LocalDateTime.now();

        for (Object[] row : reasons) {

            String reasonName = (String) row[0];
            String category = (String) row[1];

            String key = reasonName + "|" + category;

            if (existingReasons.contains(key)) {
                continue;
            }

            DimTerminationReason reason =
                    new DimTerminationReason();

            // 퇴직 사유 코드 자동 발급
            reason.setReasonCode(
                    codeSequenceService.nextCode("TR")
            );

            reason.setReasonName(reasonName);
            reason.setCategory(category);
            reason.setCreatedAt(now);
            reason.setUpdatedAt(now);

            terminationReasonRepo.save(reason);

            existingReasons.add(key);
            inserted++;
        }

        if (inserted > 0) {
            log.info(
                    "기본 퇴직 사유 데이터 생성 완료 ({}건)",
                    inserted
            );
        }
    }

    // =====================================================
    // 기본 조직 데이터 생성
    // =====================================================

    private void createDefaultOrganizations() {

        if (orgRepo.count() > 0) return;

        // {orgName, parentOrgName, orgLevel}
        List<Object[]> orgs = List.of(
            new Object[]{"경영지원본부", null, "본부"},
            new Object[]{"영업본부", null, "본부"},
            new Object[]{"MD본부", null, "본부"},
            new Object[]{"생산본부", null, "본부"},
            new Object[]{"물류본부", null, "본부"},
            new Object[]{"HR팀", "경영지원본부", "팀"},
            new Object[]{"재무팀", "경영지원본부", "팀"},
            new Object[]{"국내영업팀", "영업본부", "팀"},
            new Object[]{"온라인영업팀", "영업본부", "팀"},
            new Object[]{"아웃도어MD팀", "MD본부", "팀"},
            new Object[]{"기능성MD팀", "MD본부", "팀"}
        );

        Map<String, Long> orgIdsByName = new HashMap<>();

        for (Object[] row : orgs) {

            String orgName = (String) row[0];
            String parentOrgName = (String) row[1];

            DimOrganization org = new DimOrganization();

            org.setOrgName(orgName);

            org.setParentOrgId(
                    parentOrgName == null
                            ? null
                            : orgIdsByName.get(parentOrgName)
            );

            org.setOrgLevel((String) row[2]);
            org.setCreatedAt(LocalDateTime.now());
            org.setUpdatedAt(LocalDateTime.now());

            if (parentOrgName != null
                    && org.getParentOrgId() == null) {

                throw new IllegalStateException(
                        "상위 조직을 찾을 수 없습니다: " + parentOrgName
                );
            }

            DimOrganization saved = orgRepo.save(org);

            orgIdsByName.put(
                    orgName,
                    saved.getOrgId()
            );
        }

        log.info(
                "기본 조직 데이터 생성 완료 ({}건)",
                orgs.size()
        );
    }

    // =====================================================
    // 기본 직급 데이터 생성
    // =====================================================

    private void createDefaultPositions() {

        if (positionRepo.count() > 0) return;

        // {positionName, positionLevel}
        // positionId는 DB IDENTITY 전략으로 자동 생성됩니다.
        List<Object[]> positions = List.of(
            new Object[]{"사원", 1},
            new Object[]{"대리", 2},
            new Object[]{"과장", 3},
            new Object[]{"차장", 4},
            new Object[]{"부장", 5},
            new Object[]{"이사", 6},
            new Object[]{"상무", 7},
            new Object[]{"전무", 8},
            new Object[]{"대표", 9}
        );

        positions.forEach(p -> {

            DimPosition pos = new DimPosition();

            pos.setPositionName((String) p[0]);
            pos.setPositionLevel((Integer) p[1]);

            pos.setCreatedAt(LocalDateTime.now());
            pos.setUpdatedAt(LocalDateTime.now());

            positionRepo.save(pos);
        });

        log.info(
                "기본 직급 데이터 생성 완료 ({}건)",
                positions.size()
        );
    }

    // =====================================================
    // 기본 직무 데이터 생성
    // =====================================================

    private void createDefaultJobs() {

        if (jobRepo.count() > 0) return;

        List<String> jobs = List.of(
            "HR",
            "재무/회계",
            "영업",
            "MD",
            "디자인",
            "생산/품질",
            "물류",
            "마케팅",
            "IT/시스템"
        );

        jobs.forEach(jobName -> {

            DimJob job = new DimJob();

            job.setJobName(jobName);
            job.setCreatedAt(LocalDateTime.now());
            job.setUpdatedAt(LocalDateTime.now());

            jobRepo.save(job);
        });

        log.info(
                "기본 직무 데이터 생성 완료 ({}건)",
                jobs.size()
        );
    }

    // =====================================================
    // 기본 관리자 계정 생성
    // =====================================================

    private void createDefaultAdmin() {

        String adminEmail = "admin@themountain.co.kr";

        // 이메일을 바꿔도 같은 PK(ACC_ADMIN_001)를 다시 저장해 덮어쓰지 않도록 PK 존재도 함께 확인한다.
        if (loginAccountRepo.existsByEmail(adminEmail) || loginAccountRepo.existsById("ACC_ADMIN_001")) {
            log.info(
                    "기본 어드민 계정 이미 존재: {}",
                    adminEmail
            );
            return;
        }

        if (!employeeRepo.existsById("EMP_ADMIN_001")) {

            DimJob defaultJob = jobRepo.findAll().stream()
                    .filter(job ->
                            "IT/시스템".equals(job.getJobName())
                    )
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "기본 직무(IT/시스템)를 찾을 수 없습니다."
                            )
                    );

            DimOrganization defaultOrganization =
                    orgRepo.findAll().stream()
                            .filter(org ->
                                    "경영지원본부".equals(org.getOrgName())
                            )
                            .findFirst()
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "기본 조직(경영지원본부)을 찾을 수 없습니다."
                                    )
                            );

            DimPosition defaultPosition =
                    positionRepo.findAll().stream()
                            .filter(position ->
                                    "대표".equals(position.getPositionName())
                            )
                            .findFirst()
                            .orElseThrow(() ->
                                    new IllegalStateException(
                                            "기본 직급(대표)을 찾을 수 없습니다."
                                    )
                            );

            DimEmployee emp = new DimEmployee();

            emp.setEmployeeId("EMP_ADMIN_001");
            emp.setName("시스템관리자");
            emp.setJoinDate(LocalDate.now().minusYears(5));
            emp.setPositionId(defaultPosition.getPositionId());

            emp.setJobId(defaultJob.getJobId());
            emp.setOrgId(defaultOrganization.getOrgId());

            emp.setEmploymentType("정규");
            emp.setCreatedAt(LocalDateTime.now());
            emp.setUpdatedAt(LocalDateTime.now());

            employeeRepo.save(emp);
        }

        SysLoginAccount account = new SysLoginAccount();

        account.setAccountId("ACC_ADMIN_001");
        account.setAccountType("직원");
        account.setRefId("EMP_ADMIN_001");
        account.setEmail(adminEmail);

        account.setPasswordHash(
                passwordEncoder.encode("admin1234")
        );

        account.setStatus("활성");
        account.setRole("SUPER_ADMIN");

        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());

        loginAccountRepo.save(account);

        log.info(
                "기본 어드민 계정 생성 완료: {} / admin1234",
                adminEmail
        );
    }

    // =====================================================
    // 비회원 고객 생성
    // =====================================================

    private void createGuestCustomer() {

        if (customerRepo.existsById("GUEST")) return;

        DimCustomer guest = new DimCustomer();

        guest.setCustomerId("GUEST");
        guest.setName("비회원");
        guest.setGrade("BRONZE");
        guest.setJoinDate(LocalDate.of(2000, 1, 1));

        guest.setCreatedAt(LocalDateTime.now());
        guest.setUpdatedAt(LocalDateTime.now());

        customerRepo.save(guest);

        log.info("GUEST 고객 기준 행 생성 완료");
    }

    // =====================================================
    // 기본 판매 채널 생성
    // =====================================================

    private void createDefaultChannel() {

        if (channelRepo.existsById("CH001")) return;

        DimChannel channel = new DimChannel();

        channel.setChannelId("CH001");
        channel.setChannelName("자사몰");
        channel.setChannelType("자사몰");

        channel.setCreatedAt(LocalDateTime.now());
        channel.setUpdatedAt(LocalDateTime.now());

        channelRepo.save(channel);

        log.info("기본 채널(CH001) 생성 완료");
    }

    // =====================================================
    // 기본 창고 생성
    // =====================================================

    private void createDefaultWarehouse() {

        if (warehouseRepo.existsById("WH001")) return;

        DimWarehouse warehouse = new DimWarehouse();

        warehouse.setWarehouseId("WH001");
        warehouse.setWarehouseName("중앙물류창고");
        warehouse.setSellableYn("Y");
        warehouse.setShipPriority(1);

        warehouse.setCreatedAt(LocalDateTime.now());
        warehouse.setUpdatedAt(LocalDateTime.now());

        warehouseRepo.save(warehouse);

        log.info("기본 창고(WH001) 생성 완료");
    }

    /** 판매 상태가 비어 있는 기존 상품을 재고 원장 기준으로 채운다. */
    private void backfillProductStatus() {

        List<String> ids = productRepo.findAll().stream()
                .filter(p -> p.getStatusCode() == null)
                .map(DimProduct::getProductId)
                .toList();

        ids.forEach(inventoryService::syncStatus);

        if (!ids.isEmpty()) {
            log.info(
                    "상품 판매 상태 초기값 {}건 설정 완료",
                    ids.size()
            );
        }
    }

    // =====================================================
    // 기본 카테고리 생성
    // =====================================================

    private void createDefaultCategories() {

        if (categoryRepo.count() > 0) return;

        LocalDateTime now = LocalDateTime.now();

        // category_id는 자동 생성(Long). 상위 카테고리는 시드 코드로 연결한 뒤 생성된 ID로 저장한다.
        Map<String, Long> savedIdByCode = new HashMap<>();

        DEFAULT_CATEGORIES.forEach(c -> {

            DimCategory cat = new DimCategory();

            cat.setCategoryName((String) c[1]);
            cat.setCategoryLevel((String) c[2]);
            cat.setParentCategoryId(c[3] == null ? null : savedIdByCode.get((String) c[3]));

            cat.setCreatedAt(now);
            cat.setUpdatedAt(now);

            savedIdByCode.put((String) c[0], categoryRepo.save(cat).getCategoryId());
        });

        log.info(
                "기본 카테고리 데이터 생성 완료 ({}건)",
                DEFAULT_CATEGORIES.size()
        );
    }

    // 시드 전용 코드 {code, categoryName, categoryLevel, parentCode}. 코드는 DB에 저장하지 않고 샘플 상품 연결에만 쓴다.
    // 상위 카테고리가 먼저 저장되도록 대분류를 앞에 둔다.
    private static final List<Object[]> DEFAULT_CATEGORIES = List.of(
            new Object[]{"CAT_OUTER", "아우터", "대", null},
            new Object[]{"CAT_TOP", "상의", "대", null},
            new Object[]{"CAT_BOTTOM", "하의", "대", null},
            new Object[]{"CAT_SHOES", "신발", "대", null},
            new Object[]{"CAT_BAG", "가방", "대", null},
            new Object[]{"CAT_ACC", "액세서리", "대", null},
            new Object[]{"CAT_JACKET", "재킷", "중", "CAT_OUTER"},
            new Object[]{"CAT_VEST", "베스트", "중", "CAT_OUTER"},
            new Object[]{"CAT_FLEECE", "플리스", "중", "CAT_OUTER"},
            new Object[]{"CAT_TEE", "티셔츠", "중", "CAT_TOP"},
            new Object[]{"CAT_SHIRT", "셔츠", "중", "CAT_TOP"},
            new Object[]{"CAT_PANTS", "팬츠", "중", "CAT_BOTTOM"},
            new Object[]{"CAT_SHORT", "쇼츠", "중", "CAT_BOTTOM"},
            new Object[]{"CAT_HIKING", "등산화", "중", "CAT_SHOES"},
            new Object[]{"CAT_TRAIL", "트레일화", "중", "CAT_SHOES"},
            new Object[]{"CAT_BACKPACK", "백팩", "중", "CAT_BAG"},
            new Object[]{"CAT_POUCH", "파우치", "중", "CAT_BAG"}
    );

    /** 시드 코드 → 저장된 category_id. 카테고리명으로 조회한다. */
    private Map<String, Long> defaultCategoryIdByCode() {
        Map<String, Long> ids = new HashMap<>();
        for (Object[] c : DEFAULT_CATEGORIES) {
            categoryRepo.findFirstByCategoryName((String) c[1])
                    .ifPresent(cat -> ids.put((String) c[0], cat.getCategoryId()));
        }
        return ids;
    }

    // =====================================================
    // 기본 브랜드 생성
    // =====================================================

    private void createDefaultBrands() {

        LocalDateTime now = LocalDateTime.now();

        // {brandName, brandEngName, brandGroup, 상위 브랜드명(없으면 null), 판매 수수료율(%)}
        // 상위 브랜드(null)를 먼저 저장하고, 하위 브랜드는 저장된 상위 브랜드 ID를 지정한다(2단계).
        List<Object[]> brands = List.of(
            new Object[]{"더마운틴", "THE MOUNTAIN", "메인", null, "0"},
            new Object[]{"알파인코어", "ALPINE CORE", "서브", "더마운틴", "0"},
            new Object[]{"트레일엑스", "TRAIL-X", "서브", "더마운틴", "0"},
            new Object[]{"서밋라인", "SUMMIT LINE", "프리미엄", null, "0"},
            new Object[]{"노스페이스", "THE NORTH FACE", "메인", null, "30"},
            new Object[]{"노스페이스 화이트라벨", "THE NORTH FACE WHITE LABEL", "서브", "노스페이스", "30"},
            new Object[]{"노스페이스 키즈", "THE NORTH FACE KIDS", "서브", "노스페이스", "30"},
            new Object[]{"컬럼비아", "COLUMBIA", "메인", null, "28"},
            new Object[]{"마운틴하드웨어", "MOUNTAIN HARDWEAR", "서브", "컬럼비아", "28"},
            new Object[]{"소렐", "SOREL", "서브", "컬럼비아", "28"},
            new Object[]{"아크테릭스", "ARC'TERYX", "프리미엄", null, "35"},
            new Object[]{"파타고니아", "PATAGONIA", "메인", null, "25"},
            new Object[]{"블랙야크", "BLACKYAK", "메인", null, "22"}
        );

        Map<String, Long> brandIdByName = new HashMap<>();
        brandRepo.findAll().forEach(existing -> brandIdByName.putIfAbsent(existing.getBrandName(), existing.getBrandId()));
        int created = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (Object[] b : brands) {
                boolean isChild = b[3] != null;
                if (isChild != (pass == 1)) continue;
                if (brandIdByName.containsKey((String) b[0])) continue;

                DimBrand brand = new DimBrand();

                brand.setBrandName((String) b[0]);
                brand.setBrandEngName((String) b[1]);
                brand.setBrandGroup((String) b[2]);
                if (isChild) {
                    brand.setParentBrandId(brandIdByName.get((String) b[3]));
                }

                brand.setSellFeeRate(new BigDecimal((String) b[4]));

                brand.setCreatedAt(now);
                brand.setUpdatedAt(now);

                brandIdByName.put(brand.getBrandName(), brandRepo.save(brand).getBrandId());
                created++;
            }
        }
        log.info(
                "기본 브랜드 데이터 생성 완료 ({}건)",
                created
        );
    }

    // =====================================================
    // 기본 시즌 생성 (상품 등록의 시즌 드롭다운과 참조 검증이 쓰는 마스터)
    // =====================================================

    private void createDefaultSeasons() {

        if (seasonRepo.count() > 0) return;

        LocalDateTime now = LocalDateTime.now();

        // 시즌 코드는 연도 뒤 2자리 + 구분(SS/FW). 샘플 상품이 쓰는 26SS를 반드시 포함한다.
        for (int year : new int[]{2025, 2026}) {
            for (String half : new String[]{"SS", "FW"}) {
                String id = String.format("%02d%s", year % 100, half);
                DimSeason season = new DimSeason();
                season.setSeasonId(id);
                season.setSeasonName(id);
                season.setYear(year);
                season.setHalf(half);
                season.setCreatedAt(now);
                season.setUpdatedAt(now);
                seasonRepo.save(season);
            }
        }

        log.info("기본 시즌 데이터 생성 완료 (4건)");
    }

    // =====================================================
    // 기본 컬러 생성
    // =====================================================

    private void createDefaultColors() {

        if (colorRepo.count() > 0) return;

        LocalDateTime now = LocalDateTime.now();

        // {colorName, colorCode(HEX)} — color_id는 자동 생성
        List<Object[]> colors = List.of(
            new Object[]{"블랙", "#1A1A1A"},
            new Object[]{"화이트", "#FFFFFF"},
            new Object[]{"네이비", "#1B2A4A"},
            new Object[]{"그레이", "#808080"},
            new Object[]{"카키", "#6B6B3A"},
            new Object[]{"베이지", "#D4C5A9"},
            new Object[]{"레드", "#C0392B"},
            new Object[]{"블루", "#2980B9"},
            new Object[]{"그린", "#27AE60"},
            new Object[]{"오렌지", "#E67E22"},
            new Object[]{"스카이블루", "#87CEEB"},
            new Object[]{"다크그린", "#2C4A2E"}
        );

        colors.forEach(c -> {

            DimProductColor color = new DimProductColor();

            color.setColorName((String) c[0]);
            color.setColorCode((String) c[1]);

            color.setCreatedAt(now);
            color.setUpdatedAt(now);

            colorRepo.save(color);
        });

        log.info(
                "기본 컬러 데이터 생성 완료 ({}건)",
                colors.size()
        );
    }

    // =====================================================
    // 기본 사이즈 생성
    // =====================================================

    private void createDefaultSizes() {

        if (sizeRepo.count() > 0) return;

        LocalDateTime now = LocalDateTime.now();

        // {sizeId, sizeName, sizeType}
        List<Object[]> sizes = List.of(
            new Object[]{"SZ_A_XS", "XS", "의류"},
            new Object[]{"SZ_A_S", "S", "의류"},
            new Object[]{"SZ_A_M", "M", "의류"},
            new Object[]{"SZ_A_L", "L", "의류"},
            new Object[]{"SZ_A_XL", "XL", "의류"},
            new Object[]{"SZ_A_2XL", "2XL", "의류"},
            new Object[]{"SZ_A_3XL", "3XL", "의류"},
            new Object[]{"SZ_S_230", "230", "신발"},
            new Object[]{"SZ_S_240", "240", "신발"},
            new Object[]{"SZ_S_250", "250", "신발"},
            new Object[]{"SZ_S_260", "260", "신발"},
            new Object[]{"SZ_S_270", "270", "신발"},
            new Object[]{"SZ_S_280", "280", "신발"},
            new Object[]{"SZ_S_290", "290", "신발"},
            new Object[]{"SZ_O_FREE", "FREE", "기타"}
        );

        sizes.forEach(s -> {

            DimProductSize size = new DimProductSize();

            size.setSizeId((String) s[0]);
            size.setSizeName((String) s[1]);
            size.setSizeType((String) s[2]);

            size.setCreatedAt(now);
            size.setUpdatedAt(now);

            sizeRepo.save(size);
        });

        log.info(
                "기본 사이즈 데이터 생성 완료 ({}건)",
                sizes.size()
        );
    }

    // =====================================================
    // 샘플 상품 생성
    // =====================================================

    private void createSampleProducts() {

        // 상품 마스터가 이미 존재하면 샘플 상품을 중복 생성하지 않는다.
        // 가격 이력은 아래 초기 가격 생성 단계에서 별도로 등록한다.
        if (masterRepo.count() > 0) return;

        LocalDateTime now = LocalDateTime.now();

        // {styleCode, productName, categoryId, brandId, season, imageUrl, colors[], sizes[]}
        List<Object[]> items = List.of(

            new Object[]{
                "STY-26SS-001",
                "고어텍스 마운틴 재킷",
                "CAT_JACKET",
                "노스페이스",
                "26SS",
                "https://picsum.photos/seed/mtn0/640/800",
                new String[]{"블랙", "네이비", "카키"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-002",
                "3레이어 윈드스토퍼 재킷",
                "CAT_JACKET",
                "컬럼비아",
                "26SS",
                "https://picsum.photos/seed/mtn1/640/800",
                new String[]{"블랙", "그레이"},
                new String[]{"S", "M", "L", "XL", "2XL"}
            },

            new Object[]{
                "STY-26SS-003",
                "알파인 구스다운 베스트",
                "CAT_VEST",
                "노스페이스",
                "26SS",
                "https://picsum.photos/seed/mtn2/640/800",
                new String[]{"블랙", "네이비", "베이지"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-004",
                "하프집 플리스 자켓",
                "CAT_FLEECE",
                "파타고니아",
                "26SS",
                "https://picsum.photos/seed/mtn3/640/800",
                new String[]{"그레이", "스카이블루", "다크그린"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-005",
                "드라이핏 트레킹 티셔츠",
                "CAT_TEE",
                "블랙야크",
                "26SS",
                "https://picsum.photos/seed/mtn4/640/800",
                new String[]{"블랙", "화이트", "블루", "레드"},
                new String[]{"S", "M", "L", "XL", "2XL"}
            },

            new Object[]{
                "STY-26SS-006",
                "테크니컬 트레킹 팬츠",
                "CAT_PANTS",
                "블랙야크",
                "26SS",
                "https://picsum.photos/seed/mtn5/640/800",
                new String[]{"블랙", "카키", "그레이"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-007",
                "트레일 러닝화 프로",
                "CAT_TRAIL",
                "트레일엑스",
                "26SS",
                "https://picsum.photos/seed/mtn6/640/800",
                new String[]{"블랙", "그레이"},
                new String[]{"250", "260", "270", "280"}
            },

            new Object[]{
                "STY-26SS-008",
                "미드컷 하이킹 부츠",
                "CAT_HIKING",
                "소렐",
                "26SS",
                "https://picsum.photos/seed/mtn7/640/800",
                new String[]{"블랙", "카키"},
                new String[]{"250", "260", "270", "280", "290"}
            },

            new Object[]{
                "STY-26SS-009",
                "30L 알파인 백팩",
                "CAT_BACKPACK",
                "마운틴하드웨어",
                "26SS",
                "https://picsum.photos/seed/mtn8/640/800",
                new String[]{"블랙", "네이비", "카키"},
                new String[]{"FREE"}
            },

            new Object[]{
                "STY-26SS-010",
                "라이트다운 재킷",
                "CAT_JACKET",
                "아크테릭스",
                "26SS",
                "https://picsum.photos/seed/mtn9/640/800",
                new String[]{"블랙", "다크그린"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-011",
                "쿨맥스 반팔 베이스레이어",
                "CAT_TEE",
                "노스페이스 화이트라벨",
                "26SS",
                "https://picsum.photos/seed/mtn10/640/800",
                new String[]{"화이트", "그레이", "블루"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-012",
                "립스톱 트레킹 셔츠",
                "CAT_SHIRT",
                "블랙야크",
                "26SS",
                "https://picsum.photos/seed/mtn11/640/800",
                new String[]{"베이지", "카키", "네이비"},
                new String[]{"S", "M", "L", "XL", "2XL"}
            },

            new Object[]{
                "STY-26SS-013",
                "스트레치 하이킹 팬츠",
                "CAT_PANTS",
                "알파인코어",
                "26SS",
                "https://picsum.photos/seed/mtn12/640/800",
                new String[]{"블랙", "그레이", "카키"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-014",
                "트레일 러닝 쇼츠",
                "CAT_SHORT",
                "트레일엑스",
                "26SS",
                "https://picsum.photos/seed/mtn13/640/800",
                new String[]{"블랙", "블루", "오렌지"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-015",
                "마이크로 플리스 후디",
                "CAT_FLEECE",
                "노스페이스 키즈",
                "26SS",
                "https://picsum.photos/seed/mtn14/640/800",
                new String[]{"그레이", "네이비", "베이지"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-016",
                "서밋 패커블 다운 베스트",
                "CAT_VEST",
                "서밋라인",
                "26SS",
                "https://picsum.photos/seed/mtn15/640/800",
                new String[]{"블랙", "네이비"},
                new String[]{"S", "M", "L", "XL"}
            },

            new Object[]{
                "STY-26SS-017",
                "경량 트레킹화",
                "CAT_HIKING",
                "컬럼비아",
                "26SS",
                "https://picsum.photos/seed/mtn16/640/800",
                new String[]{"그레이", "블랙"},
                new String[]{"250", "260", "270", "280"}
            },

            new Object[]{
                "STY-26SS-018",
                "트레일 러닝화 라이트",
                "CAT_TRAIL",
                "트레일엑스",
                "26SS",
                "https://picsum.photos/seed/mtn17/640/800",
                new String[]{"오렌지", "블루", "블랙"},
                new String[]{"250", "260", "270", "280"}
            },

            new Object[]{
                "STY-26SS-019",
                "20L 데이 백팩",
                "CAT_BACKPACK",
                "더마운틴",
                "26SS",
                "https://picsum.photos/seed/mtn18/640/800",
                new String[]{"블랙", "그린", "레드"},
                new String[]{"FREE"}
            },

            new Object[]{
                "STY-26SS-020",
                "트레킹 멀티 파우치",
                "CAT_POUCH",
                "파타고니아",
                "26SS",
                "https://picsum.photos/seed/mtn19/640/800",
                new String[]{"블랙", "카키", "오렌지"},
                new String[]{"FREE"}
            }
        );

        Map<String, Long> brandIdByName = brandRepo.findAll().stream()
                .collect(Collectors.toMap(
                        DimBrand::getBrandName,
                        DimBrand::getBrandId,
                        (a, b) -> a
                ));

        Map<String, Long> categoryIdByCode = defaultCategoryIdByCode();

        int totalSku = 0;

        // 샘플 상품 스타일 코드는 서버 발급 형식(STY-시즌-###)과 같게 쓰고, 상품 등록·수정의 스타일 존재 검증과 맞도록 컬렉션·스타일 마스터를 함께 만든다.
        DimCollection collection = new DimCollection();
        collection.setCollectionName("26SS 기본 컬렉션");
        collection.setSeasonId("26SS");
        collection.setCreatedAt(now);
        collection.setUpdatedAt(now);
        Long collectionId = collectionRepo.save(collection).getCollectionId();

        for (Object[] item : items) {

            String styleCode = (String) item[0];
            String productName = (String) item[1];
            Long categoryId = categoryIdByCode.get((String) item[2]);
            if (categoryId == null) {
                throw new IllegalStateException("기본 카테고리를 찾을 수 없습니다: " + item[2]);
            }
            String brandName = (String) item[3];
            Long brandId = brandIdByName.get(brandName);
            if (brandId == null) {
                log.warn("기본 브랜드를 찾을 수 없어 상품을 건너뜁니다: {} ({})", brandName, styleCode);
                continue;
            }
            String season = (String) item[4];
            String imageUrl = (String) item[5];
            String[] colors = (String[]) item[6];
            String[] sizes = (String[]) item[7];

            DimProductStyle style = new DimProductStyle();
            style.setStyleCode(styleCode);
            style.setStyleName(productName);
            style.setCategoryId(categoryId);
            style.setBrandId(brandId);
            style.setCollectionId(collectionId);
            style.setCreatedAt(now);
            style.setUpdatedAt(now);
            styleRepo.save(style);

            // 1. 상품 마스터 생성
            String masterProductId = UUID.randomUUID().toString();

            DimProductMaster master = new DimProductMaster();

            master.setMasterProductId(masterProductId);
            master.setStyleCode(styleCode);
            master.setProductName(productName);
            master.setCategoryId(categoryId);
            master.setBrandId(brandId);
            master.setSeason(season);
            master.setImageUrl(imageUrl);

            master.setCreatedAt(now);
            master.setUpdatedAt(now);

            masterRepo.save(master);

            // 2. SKU 및 상품 옵션 연결 생성
            for (String color : colors) {
                for (String size : sizes) {

                    String skuProductId = UUID.randomUUID().toString();

                    String skuCode = styleCode + "-"
                            + color.substring(0, Math.min(2, color.length()))
                            + "-" + size;

                    DimProduct sku = new DimProduct();

                    sku.setProductId(skuProductId);
                    sku.setStyleCode(styleCode);
                    sku.setProductName(productName);
                    sku.setCategoryId(categoryId);
                    sku.setBrandId(brandId);
                    sku.setSeason(season);
                    sku.setColor(color);
                    sku.setSize(size);
                    sku.setImageUrl(imageUrl);
                    sku.setStatusCode("입고예정");

                    sku.setCreatedAt(now);
                    sku.setUpdatedAt(now);

                    productRepo.save(sku);

                    DimProductOption option = new DimProductOption();

                    option.setMasterProductId(masterProductId);
                    option.setSkuProductId(skuProductId);
                    option.setSkuCode(skuCode);
                    option.setColor(color);
                    option.setSize(size);

                    option.setCreatedAt(now);
                    option.setUpdatedAt(now);

                    optionRepo.save(option);

                    totalSku++;
                }
            }
        }

        log.info(
                "샘플 상품 생성 완료 — 마스터 {}건, SKU {}건",
                items.size(),
                totalSku
        );
    }

    // =====================================================
    // 기본 가격 정책 생성
    // =====================================================

    private void createDefaultPricePolicy() {

        if (pricePolicyRepo.findFirstByPolicyName(DEFAULT_PRICE_POLICY_NAME).isPresent()) return;

        DimPricePolicy policy = new DimPricePolicy();

        policy.setPolicyName(DEFAULT_PRICE_POLICY_NAME);

        policy.setCreatedAt(LocalDateTime.now());
        policy.setUpdatedAt(LocalDateTime.now());

        pricePolicyRepo.save(policy);

        log.info("기본 가격 정책 생성 완료: {}", DEFAULT_PRICE_POLICY_NAME);
    }

    private static final String DEFAULT_PRICE_POLICY_NAME = "정상가";

    // =====================================================
    // 샘플 상품 정상가 자동 등록
    // =====================================================

    private void createSampleProductPrices() {

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        int inserted = 0;

        Long defaultPolicyId = pricePolicyRepo.findFirstByPolicyName(DEFAULT_PRICE_POLICY_NAME)
                .map(DimPricePolicy::getPolicyId)
                .orElseThrow(() -> new IllegalStateException("기본 가격 정책이 없습니다."));

        List<DimProductMaster> masters = masterRepo.findAll();

        for (DimProductMaster master : masters) {

            BigDecimal price = getSamplePrice(master.getStyleCode());

            if (price == null) continue;

            if (!priceHistoryRepo.findByProductId(
                    master.getMasterProductId()
            ).isEmpty()) {
                continue;
            }

            HistProductPrice history = new HistProductPrice();

            history.setProductId(master.getMasterProductId());
            history.setPolicyId(defaultPolicyId);
            history.setPrice(price);
            history.setEffectiveFrom(today);
            history.setEffectiveTo(null);

            history.setCreatedAt(now);
            history.setUpdatedAt(now);

            priceHistoryRepo.save(history);

            inserted++;

            log.info(
                    "상품 정상가 등록: {} / {} / {}원",
                    master.getProductName(),
                    master.getStyleCode(),
                    price
            );
        }

        log.info(
                "샘플 상품 정상가 자동 등록 완료: {}건",
                inserted
        );
    }

    // =====================================================
    // 상품별 초기 정상가
    // =====================================================

    private BigDecimal getSamplePrice(String styleCode) {

        if (styleCode == null) return null;

        return switch (styleCode) {
            case "STY-26SS-001" -> new BigDecimal("399000");
            case "STY-26SS-002" -> new BigDecimal("329000");
            case "STY-26SS-003" -> new BigDecimal("229000");
            case "STY-26SS-004" -> new BigDecimal("139000");
            case "STY-26SS-005" -> new BigDecimal("79000");
            case "STY-26SS-006" -> new BigDecimal("149000");
            case "STY-26SS-007" -> new BigDecimal("189000");
            case "STY-26SS-008" -> new BigDecimal("209999");
            case "STY-26SS-009" -> new BigDecimal("159000");
            case "STY-26SS-010" -> new BigDecimal("359000");
            case "STY-26SS-011" -> new BigDecimal("69000");
            case "STY-26SS-012" -> new BigDecimal("119000");
            case "STY-26SS-013" -> new BigDecimal("129000");
            case "STY-26SS-014" -> new BigDecimal("59000");
            case "STY-26SS-015" -> new BigDecimal("149000");
            case "STY-26SS-016" -> new BigDecimal("259000");
            case "STY-26SS-017" -> new BigDecimal("169000");
            case "STY-26SS-018" -> new BigDecimal("159000");
            case "STY-26SS-019" -> new BigDecimal("109000");
            case "STY-26SS-020" -> new BigDecimal("29000");
            default -> null;
        };
    }

    // =====================================================
    // 샘플 이벤트 생성
    // =====================================================

    private void createSampleEvents() {

        if (eventRepo.count() > 0) return;

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        Map<String, Long> categoryIdByCode = defaultCategoryIdByCode();

        // {eventName, eventType, startDate, endDate, imageUrl, description, linkUrl}
        List<Object[]> events = List.of(
            new Object[]{
                "26SS 그랜드 오픈 기획전",
                "창립기념",
                today.minusDays(7),
                today.plusDays(30),
                "https://picsum.photos/seed/event1/800/400",
                "26SS 시즌 신상품을 한곳에서 만나보세요.",
                "/products"
            },
            new Object[]{
                "장마철 방수 아우터 기획전",
                "시즌세일",
                today.minusDays(3),
                today.plusDays(45),
                "https://picsum.photos/seed/event2/800/400",
                "비 오는 날에도 든든한 방수 아우터를 준비했습니다.",
                "/products?category=" + categoryIdByCode.get("CAT_OUTER")
            },
            new Object[]{
                "가을 트레킹 시즌 워밍업",
                "시즌세일",
                today.plusDays(14),
                today.plusDays(60),
                "https://picsum.photos/seed/event3/800/400",
                "가을 산행 시즌을 앞두고 트레킹 신발을 미리 준비하세요.",
                "/products?category=" + categoryIdByCode.get("CAT_SHOES")
            }
        );

        for (Object[] e : events) {

            DimEvent event = new DimEvent();

            event.setEventName((String) e[0]);
            event.setEventType((String) e[1]);
            event.setStartDate((LocalDate) e[2]);
            event.setEndDate((LocalDate) e[3]);
            event.setImageUrl((String) e[4]);
            event.setDescription((String) e[5]);
            event.setLinkUrl((String) e[6]);

            event.setCreatedAt(now);
            event.setUpdatedAt(now);

            eventRepo.save(event);
        }

        log.info("샘플 이벤트 생성 완료 ({}건)", events.size());
    }
}
