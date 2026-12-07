package com.themountain.api.service;

import com.themountain.api.dto.masterdata.DimHomepageContentRequest;
import com.themountain.api.dto.masterdata.DimHomepageContentResponse;
import com.themountain.api.entity.DimHomepageContent;
import com.themountain.api.exception.BusinessRuleException;
import com.themountain.api.repository.DimHomepageContentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 메인 페이지 콘텐츠. 영역은 HERO(영구 기본 슬라이드), HERO_2~HERO_{MAX_HERO_SLIDES}(추가·삭제 가능한 슬라이드), BRAND다.
 * 초기값(샘플 데이터)의 유일한 출처는 이 클래스의 {@link #defaultOf}이고, 초기화 API도 같은 값을 쓴다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HomepageContentService implements CommandLineRunner {
    public static final int MAX_HERO_SLIDES = 5;

    private static final String HERO = "HERO";
    private static final String BRAND = "BRAND";
    private static final List<String> SEED_SECTIONS = List.of(HERO, "HERO_2", "HERO_3", BRAND);

    private record Defaults(String eyebrow, String title, String description,
                            String buttonText, String buttonLink, String textColor) { }

    private static final Map<String, Defaults> DEFAULTS = Map.of(
            HERO, new Defaults("THE MOUNTAIN", "자연을 입고,\n일상을 걷다.",
                    "더마운틴과 함께하는\n더 특별한 아웃도어 라이프", "쇼핑 시작하기", "/products", "#26332D"),
            "HERO_2", new Defaults("THE MOUNTAIN", "산이 부르면,\n가볍게 떠나다.",
                    "방수·방한·투습 기능을 갖춘\n올 시즌 아우터 컬렉션", "컬렉션 보기", "/products", "#26332D"),
            "HERO_3", new Defaults("THE MOUNTAIN", "가볍게 시작해,\n오래도록 편안하다.",
                    "산에서 검증한 기능을 일상으로 가져왔습니다.", "신상품 보기", "/products?sort=new", "#26332D"),
            BRAND, new Defaults("THE MOUNTAIN", "산의 기준을,\n일상의 기준으로.",
                    "더마운틴은 자연을 사랑하는 모든 이들의\n일상이 더 특별해지도록 함께합니다.",
                    "브랜드 스토리 보기", "/events", "#26332D"));

    // 추가한 슬라이드(HERO_4 이후)의 시작 내용
    private static final Defaults NEW_SLIDE = new Defaults("THE MOUNTAIN", "", "", "", "/products", "#26332D");

    private final DimHomepageContentRepository repository;
    private final ImageService imageService;

    @Override
    @Transactional
    public void run(String... args) { initializeDefaults(); }

    @Transactional
    public void initializeDefaults() {
        for (String code : SEED_SECTIONS) {
            if (repository.existsById(code)) continue;
            DimHomepageContent content = new DimHomepageContent();
            content.setSectionCode(code);
            content.setCreatedAt(LocalDateTime.now());
            applyDefaults(content);
            repository.save(content);
            log.info("홈페이지 기본 콘텐츠 생성 완료: {}", code);
        }
    }

    private static Defaults defaultOf(String sectionCode) {
        return DEFAULTS.getOrDefault(sectionCode, NEW_SLIDE);
    }

    // 문구·버튼·글자색·노출 여부를 초기값으로 되돌린다. 이미지 파일 정리는 호출하는 쪽이 한다.
    private void applyDefaults(DimHomepageContent content) {
        Defaults d = defaultOf(content.getSectionCode());
        content.setEyebrow(d.eyebrow());
        content.setTitle(d.title());
        content.setDescription(d.description());
        content.setButtonText(d.buttonText());
        content.setButtonLink(d.buttonLink());
        content.setTextColor(d.textColor());
        content.setImageUrl(null);
        content.setVisibleYn("Y");
        content.setUpdatedAt(LocalDateTime.now());
    }

    // 쇼핑몰 홈과 어드민이 같은 목록을 쓴다. 노출 여부 필터는 쇼핑몰(Home.jsx)이 한다.
    @Transactional(readOnly = true)
    public List<DimHomepageContentResponse> getAll() {
        return repository.findAll().stream()
                .filter(c -> isValidCode(c.getSectionCode()))
                .sorted(Comparator.comparingInt(c -> displayOrder(c.getSectionCode())))
                .map(DimHomepageContentResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DimHomepageContentResponse getBySectionCode(String sectionCode) {
        return DimHomepageContentResponse.from(findEntityBySectionCode(sectionCode));
    }

    private DimHomepageContent findEntityBySectionCode(String sectionCode) {
        return repository.findById(normalizeSectionCode(sectionCode))
                .orElseThrow(() -> BusinessRuleException.notFound("홈페이지 영역을 찾을 수 없습니다."));
    }

    @Transactional
    public DimHomepageContentResponse update(String sectionCode, DimHomepageContentRequest request) {
        DimHomepageContent content = findEntityBySectionCode(sectionCode);
        if ("N".equals(request.getVisibleYn()) && HERO.equals(content.getSectionCode())) {
            throw BusinessRuleException.badRequest("메인 히어로 1은 숨길 수 없습니다.");
        }
        if (request.getEyebrow() != null) content.setEyebrow(request.getEyebrow());
        if (request.getTitle() != null) content.setTitle(request.getTitle());
        if (request.getDescription() != null) content.setDescription(request.getDescription());
        if (request.getButtonText() != null) content.setButtonText(request.getButtonText());
        if (request.getButtonLink() != null) content.setButtonLink(request.getButtonLink());
        if (request.getTextColor() != null) content.setTextColor(request.getTextColor());
        if (request.getVisibleYn() != null) content.setVisibleYn(request.getVisibleYn());
        content.setUpdatedAt(LocalDateTime.now());
        return DimHomepageContentResponse.from(repository.save(content));
    }

    /** 히어로 슬라이드를 한 장 추가한다. 비어 있는 가장 작은 번호(HERO_2~)를 쓰고, 최대 장수를 넘길 수 없다. */
    @Transactional
    public DimHomepageContentResponse addHeroSlide() {
        for (int no = 2; no <= MAX_HERO_SLIDES; no++) {
            String code = HERO + "_" + no;
            if (repository.existsById(code)) continue;
            DimHomepageContent content = new DimHomepageContent();
            content.setSectionCode(code);
            content.setCreatedAt(LocalDateTime.now());
            applyDefaults(content);
            log.info("히어로 슬라이드 추가: {}", code);
            return DimHomepageContentResponse.from(repository.save(content));
        }
        throw BusinessRuleException.badRequest("히어로 슬라이드는 최대 " + MAX_HERO_SLIDES + "장까지 추가할 수 있습니다.");
    }

    /** 추가한 히어로 슬라이드(HERO_2~)를 삭제한다. 메인 히어로 1과 브랜드 소개는 삭제할 수 없다. */
    @Transactional
    public void deleteHeroSlide(String sectionCode) {
        DimHomepageContent content = findEntityBySectionCode(sectionCode);
        if (heroSlideNo(content.getSectionCode()) < 2) {
            throw BusinessRuleException.badRequest("메인 히어로 1과 브랜드 소개는 삭제할 수 없습니다.");
        }
        String imageUrl = content.getImageUrl();
        repository.delete(content);
        imageService.deleteImageFile(imageUrl);
        log.info("히어로 슬라이드 삭제: {}", content.getSectionCode());
    }

    /** 한 영역을 초기값(샘플 데이터)으로 되돌린다. 올려 둔 이미지는 지운다. */
    @Transactional
    public DimHomepageContentResponse resetSection(String sectionCode) {
        DimHomepageContent content = findEntityBySectionCode(sectionCode);
        String imageUrl = content.getImageUrl();
        applyDefaults(content);
        DimHomepageContent saved = repository.save(content);
        imageService.deleteImageFile(imageUrl);
        log.info("홈페이지 영역 초기화: {}", saved.getSectionCode());
        return DimHomepageContentResponse.from(saved);
    }

    /** 전체를 처음 상태(HERO·HERO_2·HERO_3·BRAND)로 되돌린다. 추가한 슬라이드는 삭제하고 이미지는 모두 지운다. */
    @Transactional
    public List<DimHomepageContentResponse> resetAll() {
        List<DimHomepageContent> all = repository.findAll();
        List<String> imageUrls = all.stream().map(DimHomepageContent::getImageUrl).toList();
        for (DimHomepageContent content : all) {
            if (!SEED_SECTIONS.contains(content.getSectionCode())) repository.delete(content);
        }
        repository.flush();
        for (DimHomepageContent content : all) {
            if (SEED_SECTIONS.contains(content.getSectionCode())) {
                applyDefaults(content);
                repository.save(content);
            }
        }
        initializeDefaults();
        for (String imageUrl : imageUrls) imageService.deleteImageFile(imageUrl);
        log.info("홈페이지 콘텐츠 전체 초기화");
        return getAll();
    }

    /** 이미지 파일을 저장하고 해당 영역의 이미지를 교체한다. (JPG/PNG/WEBP) */
    @Transactional
    public DimHomepageContentResponse uploadImage(String sectionCode, MultipartFile file) {
        if (file == null || file.isEmpty()) throw BusinessRuleException.badRequest("이미지 파일을 선택해 주세요.");
        String extension = imageService.allowedExtension(file.getContentType());
        if (extension == null) throw BusinessRuleException.badRequest("JPG, PNG, WEBP 이미지만 업로드할 수 있습니다.");
        String normalized = findEntityBySectionCode(sectionCode).getSectionCode();
        String filename = normalized.toLowerCase() + "_" + UUID.randomUUID().toString().replace("-", "") + extension;
        try {
            return updateImage(normalized, imageService.saveFile("homepage", filename, file));
        } catch (IOException e) {
            throw new BusinessRuleException(HttpStatus.INTERNAL_SERVER_ERROR, "이미지 파일 저장에 실패했습니다.", e);
        }
    }

    @Transactional
    public DimHomepageContentResponse updateImage(String sectionCode, String imageUrl) {
        DimHomepageContent content = findEntityBySectionCode(sectionCode);
        String previousImageUrl = content.getImageUrl();
        content.setImageUrl(imageUrl);
        content.setUpdatedAt(LocalDateTime.now());
        DimHomepageContent saved = repository.save(content);
        if (previousImageUrl != null && !previousImageUrl.equals(imageUrl)) imageService.deleteImageFile(previousImageUrl);
        return DimHomepageContentResponse.from(saved);
    }

    @Transactional
    public DimHomepageContentResponse deleteImage(String sectionCode) {
        DimHomepageContent content = findEntityBySectionCode(sectionCode);
        imageService.deleteImageFile(content.getImageUrl());
        content.setImageUrl(null);
        content.setUpdatedAt(LocalDateTime.now());
        return DimHomepageContentResponse.from(repository.save(content));
    }

    // HERO_n 의 n(2 이상). HERO_ 형식이 아니면 0.
    private static int heroSlideNo(String sectionCode) {
        if (sectionCode == null || !sectionCode.startsWith(HERO + "_")) return 0;
        try {
            return Integer.parseInt(sectionCode.substring(HERO.length() + 1));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static boolean isValidCode(String sectionCode) {
        if (HERO.equals(sectionCode) || BRAND.equals(sectionCode)) return true;
        int no = heroSlideNo(sectionCode);
        return no >= 2 && no <= MAX_HERO_SLIDES;
    }

    // 표시 순서: HERO, HERO_2, ... , BRAND
    private static int displayOrder(String sectionCode) {
        if (HERO.equals(sectionCode)) return 1;
        if (BRAND.equals(sectionCode)) return 1000;
        return heroSlideNo(sectionCode);
    }

    private String normalizeSectionCode(String sectionCode) {
        String normalized = sectionCode == null ? "" : sectionCode.trim().toUpperCase();
        if (!isValidCode(normalized)) throw BusinessRuleException.badRequest("지원하지 않는 홈페이지 영역 코드입니다.");
        return normalized;
    }
}
